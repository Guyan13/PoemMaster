package com.poemaster.service.poetry.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.poetry.*;
import com.poemaster.entity.poetry.FlowerCommandRoom;
import com.poemaster.entity.poetry.FlowerCommandRoomPlayer;
import com.poemaster.entity.user.User;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.poetry.FlowerCommandRoomMapper;
import com.poemaster.mapper.poetry.FlowerCommandRoomPlayerMapper;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.poetry.FlowerCommandRoomService;
import com.poemaster.util.RedisCacheHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlowerCommandRoomServiceImpl implements FlowerCommandRoomService {

    private static final String ROOM_KEY_PREFIX = "poem:game:room:";
    private static final String USED_POEMS_PREFIX = "poem:game:used:";
    private static final long ROOM_TTL_HOURS = 24;
    private static final List<String> KEYWORDS = List.of("花", "月", "春", "山", "水", "风", "雨", "雪");
    private static final String GAME_TOPIC_PREFIX = "/topic/game/";

    private final FlowerCommandRoomMapper roomMapper;
    private final FlowerCommandRoomPlayerMapper playerMapper;
    private final UserMapper userMapper;
    private final RedisCacheHelper redisCacheHelper;
    private final StringRedisTemplate stringRedisTemplate;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoomResponse createRoom(Long userId, RoomCreateRequest request) {
        FlowerCommandRoom room = new FlowerCommandRoom();
        room.setKeyword(request.getKeyword() != null ? request.getKeyword() : getRandomKeyword());
        room.setMode(request.getMode() != null ? request.getMode() : "duel");
        room.setHostId(userId);
        room.setStatus("waiting");
        room.setMaxPlayers(request.getMaxPlayers() != null ? request.getMaxPlayers() : 10);
        roomMapper.insert(room);

        addPlayerToRoom(room.getId(), userId);
        cacheRoomState(room.getId());
        pushRoomUpdate(room.getId());

        return buildRoomResponse(room.getId(), userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoomResponse joinRoom(Long userId, Long roomId) {
        FlowerCommandRoom room = getRoom(roomId);
        if (!"waiting".equals(room.getStatus())) {
            throw new BusinessException("房间已开始或已结束");
        }

        Long playerCount = playerMapper.selectCount(
                new LambdaQueryWrapper<FlowerCommandRoomPlayer>()
                        .eq(FlowerCommandRoomPlayer::getRoomId, roomId)
                        .eq(FlowerCommandRoomPlayer::getDeleted, 0));
        if (playerCount >= room.getMaxPlayers()) {
            throw new BusinessException("房间已满");
        }

        addPlayerToRoom(roomId, userId);
        cacheRoomState(roomId);
        pushRoomUpdate(roomId);
        return buildRoomResponse(roomId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoomResponse readyRoom(Long userId, Long roomId) {
        FlowerCommandRoom room = getRoom(roomId);
        if (!"waiting".equals(room.getStatus())) {
            throw new BusinessException("房间已开始或已结束");
        }

        FlowerCommandRoomPlayer player = getPlayer(roomId, userId);
        player.setIsReady(true);
        playerMapper.updateById(player);

        // 检测所有存活玩家是否全部准备就绪
        List<FlowerCommandRoomPlayer> alivePlayers = getAlivePlayers(roomId);
        boolean allReady = alivePlayers.stream().allMatch(p -> Boolean.TRUE.equals(p.getIsReady()));
        if (allReady && alivePlayers.size() >= 2) {
            room.setStatus("playing");
            room.setStartedAt(Instant.now());
            roomMapper.updateById(room);
            log.info("房间自动开始对战: roomId={}, players={}", roomId, alivePlayers.size());
        }

        cacheRoomState(roomId);
        pushRoomUpdate(roomId);
        return buildRoomResponse(roomId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoomResponse submitPoem(Long userId, Long roomId, RoomSubmitRequest request) {
        FlowerCommandRoom room = getRoom(roomId);
        if (!"playing".equals(room.getStatus())) {
            throw new BusinessException("房间未开始对战");
        }

        FlowerCommandRoomPlayer player = getPlayer(roomId, userId);
        if (Boolean.TRUE.equals(player.getEliminated()) || Boolean.TRUE.equals(player.getForfeited())) {
            throw new BusinessException("已淘汰或已退出");
        }

        // 重复检测
        String content = request.getContent() != null ? request.getContent().trim() : "";
        String usedKey = USED_POEMS_PREFIX + roomId;
        Boolean isDuplicate = stringRedisTemplate.opsForSet().isMember(usedKey, content);
        if (Boolean.TRUE.equals(isDuplicate)) {
            throw new BusinessException("该诗句已被使用，请换一句");
        }

        boolean valid = isValidPoemLine(content, room.getKeyword());
        if (valid) {
            player.setScore(player.getScore() + 10);
            stringRedisTemplate.opsForSet().add(usedKey, content);
            stringRedisTemplate.expire(usedKey, ROOM_TTL_HOURS, TimeUnit.HOURS);
        } else {
            player.setScore(Math.max(0, player.getScore() - 5));
        }
        player.setIsReady(false);
        playerMapper.updateById(player);

        checkAndFinishGame(roomId);
        cacheRoomState(roomId);
        pushRoomUpdate(roomId);
        return buildRoomResponse(roomId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoomResponse forfeitRoom(Long userId, Long roomId) {
        FlowerCommandRoomPlayer player = getPlayer(roomId, userId);
        player.setForfeited(true);
        player.setEliminated(true);
        playerMapper.updateById(player);

        checkAndFinishGame(roomId);
        cacheRoomState(roomId);
        pushRoomUpdate(roomId);
        return buildRoomResponse(roomId, userId);
    }

    @Override
    public RoomResultResponse getResult(Long userId, Long roomId) {
        FlowerCommandRoom room = getRoom(roomId);
        List<FlowerCommandRoomPlayer> players = playerMapper.selectList(
                new LambdaQueryWrapper<FlowerCommandRoomPlayer>()
                        .eq(FlowerCommandRoomPlayer::getRoomId, roomId)
                        .eq(FlowerCommandRoomPlayer::getDeleted, 0));

        RoomResultResponse response = new RoomResultResponse();
        response.setRoomId(roomId);
        response.setKeyword(room.getKeyword());
        response.setStatus(room.getStatus());
        response.setPlayers(players.stream().map(this::convertPlayer).collect(Collectors.toList()));
        response.setWinnerId(players.stream()
                .filter(p -> !Boolean.TRUE.equals(p.getEliminated()))
                .max(Comparator.comparingInt(FlowerCommandRoomPlayer::getScore))
                .map(FlowerCommandRoomPlayer::getUserId).orElse(null));
        return response;
    }

    @Override
    public RoomResponse getRoomState(Long userId, Long roomId) {
        // 优先尝试从缓存读取，减少数据库压力（前端轮询 1.2s 一次）
        String key = ROOM_KEY_PREFIX + roomId;
        try {
            RoomResponse cached = redisCacheHelper.getObject(key, RoomResponse.class);
            if (cached != null) {
                cached.setCurrentUserId(userId);
                cached.setElapsedSeconds(calculateElapsedSeconds(roomId));
                cached.setPhase(mapPhase(cached.getStatus()));
                return cached;
            }
        } catch (Exception e) {
            log.warn("读取房间缓存失败: roomId={}", roomId, e);
        }
        return buildRoomResponse(roomId, userId);
    }

    private FlowerCommandRoom getRoom(Long roomId) {
        FlowerCommandRoom room = roomMapper.selectById(roomId);
        if (room == null || room.getDeleted() == 1) {
            throw new BusinessException("房间不存在");
        }
        return room;
    }

    private FlowerCommandRoomPlayer getPlayer(Long roomId, Long userId) {
        FlowerCommandRoomPlayer player = playerMapper.selectOne(
                new LambdaQueryWrapper<FlowerCommandRoomPlayer>()
                        .eq(FlowerCommandRoomPlayer::getRoomId, roomId)
                        .eq(FlowerCommandRoomPlayer::getUserId, userId)
                        .eq(FlowerCommandRoomPlayer::getDeleted, 0));
        if (player == null) {
            throw new BusinessException("不在房间中");
        }
        return player;
    }

    private List<FlowerCommandRoomPlayer> getAlivePlayers(Long roomId) {
        return playerMapper.selectList(
                new LambdaQueryWrapper<FlowerCommandRoomPlayer>()
                        .eq(FlowerCommandRoomPlayer::getRoomId, roomId)
                        .eq(FlowerCommandRoomPlayer::getDeleted, 0)
                        .eq(FlowerCommandRoomPlayer::getEliminated, false)
                        .eq(FlowerCommandRoomPlayer::getForfeited, false));
    }

    private void addPlayerToRoom(Long roomId, Long userId) {
        FlowerCommandRoomPlayer existing = playerMapper.selectOne(
                new LambdaQueryWrapper<FlowerCommandRoomPlayer>()
                        .eq(FlowerCommandRoomPlayer::getRoomId, roomId)
                        .eq(FlowerCommandRoomPlayer::getUserId, userId)
                        .eq(FlowerCommandRoomPlayer::getDeleted, 0));
        if (existing != null) {
            return;
        }
        FlowerCommandRoomPlayer player = new FlowerCommandRoomPlayer();
        player.setRoomId(roomId);
        player.setUserId(userId);
        player.setIsReady(false);
        player.setScore(0);
        player.setEliminated(false);
        player.setForfeited(false);
        player.setJoinedAt(Instant.now());
        playerMapper.insert(player);
    }

    private void checkAndFinishGame(Long roomId) {
        FlowerCommandRoom room = getRoom(roomId);
        if ("finished".equals(room.getStatus())) {
            return;
        }
        long remaining = playerMapper.selectCount(
                new LambdaQueryWrapper<FlowerCommandRoomPlayer>()
                        .eq(FlowerCommandRoomPlayer::getRoomId, roomId)
                        .eq(FlowerCommandRoomPlayer::getDeleted, 0)
                        .eq(FlowerCommandRoomPlayer::getEliminated, false));
        if (remaining <= 1) {
            room.setStatus("finished");
            room.setFinishedAt(Instant.now());
            roomMapper.updateById(room);
            log.info("房间对战结束: roomId={}", roomId);
        }
    }

    private void cacheRoomState(Long roomId) {
        try {
            RoomResponse response = buildRoomResponse(roomId, null);
            redisCacheHelper.setObject(ROOM_KEY_PREFIX + roomId, response, ROOM_TTL_HOURS, TimeUnit.HOURS);
        } catch (Exception e) {
            log.warn("缓存房间状态失败: roomId={}", roomId, e);
        }
    }

    private void pushRoomUpdate(Long roomId) {
        try {
            RoomResponse response = buildRoomResponse(roomId, null);
            messagingTemplate.convertAndSend(GAME_TOPIC_PREFIX + roomId, response);
        } catch (Exception e) {
            log.error("WebSocket 房间状态推送失败: roomId={}", roomId, e);
        }
    }

    private RoomResponse buildRoomResponse(Long roomId, Long currentUserId) {
        FlowerCommandRoom room = getRoom(roomId);
        List<FlowerCommandRoomPlayer> players = playerMapper.selectList(
                new LambdaQueryWrapper<FlowerCommandRoomPlayer>()
                        .eq(FlowerCommandRoomPlayer::getRoomId, roomId)
                        .eq(FlowerCommandRoomPlayer::getDeleted, 0));

        RoomResponse response = new RoomResponse();
        response.setRoomId(roomId);
        response.setMatchId(String.valueOf(roomId));
        response.setKeyword(room.getKeyword());
        response.setRequestedKeyword(room.getKeyword());
        response.setMode(room.getMode());
        response.setStatus(mapStatusForFrontend(room.getStatus()));
        response.setPhase(mapPhase(room.getStatus()));
        response.setMaxPlayers(room.getMaxPlayers());
        response.setProgress("waiting".equals(room.getStatus()) ? 100 : 100);
        response.setElapsedSeconds(calculateElapsedSeconds(room));
        response.setExpanded(false);
        response.setCurrentUserId(currentUserId);
        response.setPlayers(players.stream().map(this::convertPlayer).collect(Collectors.toList()));
        response.setMessages(Collections.emptyList());

        if ("finished".equals(room.getStatus())) {
            response.setResult(buildResult(roomId));
        }
        return response;
    }

    private RoomPlayerResponse convertPlayer(FlowerCommandRoomPlayer p) {
        RoomPlayerResponse r = new RoomPlayerResponse();
        r.setId(p.getUserId());
        r.setUserId(p.getUserId());
        User user = userMapper.selectById(p.getUserId());
        r.setNickname(user != null ? user.getNickname() : null);
        r.setAvatar(user != null ? user.getAvatarUrl() : null);
        r.setLevel(user != null ? user.getLevel() : null);
        r.setRegion(""); // 用户实体暂无 region 字段
        r.setReady(p.getIsReady());
        r.setIsReady(p.getIsReady());
        r.setScore(p.getScore());
        r.setEliminated(p.getEliminated());
        r.setForfeited(p.getForfeited());
        return r;
    }

    private String mapStatusForFrontend(String dbStatus) {
        return switch (dbStatus) {
            case "waiting" -> "matched"; // 前端用 matched 判断匹配成功
            case "playing" -> "playing";
            case "finished" -> "finished";
            default -> dbStatus;
        };
    }

    private String mapPhase(String dbStatus) {
        return switch (dbStatus) {
            case "waiting" -> "waiting";
            case "playing" -> "battle";
            case "finished" -> "result";
            default -> "waiting";
        };
    }

    private Integer calculateElapsedSeconds(Long roomId) {
        FlowerCommandRoom room = roomMapper.selectById(roomId);
        return calculateElapsedSeconds(room);
    }

    private Integer calculateElapsedSeconds(FlowerCommandRoom room) {
        if (room == null || room.getStartedAt() == null) {
            return 0;
        }
        long seconds = java.time.Duration.between(room.getStartedAt(), Instant.now()).getSeconds();
        return (int) Math.max(0, seconds);
    }

    private RoomBattleResultResponse buildResult(Long roomId) {
        List<FlowerCommandRoomPlayer> players = playerMapper.selectList(
                new LambdaQueryWrapper<FlowerCommandRoomPlayer>()
                        .eq(FlowerCommandRoomPlayer::getRoomId, roomId)
                        .eq(FlowerCommandRoomPlayer::getDeleted, 0));
        Long winnerId = players.stream()
                .filter(p -> !Boolean.TRUE.equals(p.getEliminated()))
                .max(Comparator.comparingInt(FlowerCommandRoomPlayer::getScore))
                .map(FlowerCommandRoomPlayer::getUserId).orElse(null);

        RoomBattleResultResponse result = new RoomBattleResultResponse();
        result.setWin(winnerId != null);
        result.setReward(10);
        return result;
    }

    /**
     * 校验诗句是否有效：含关键字 + 至少5字 + 含至少2个中文字符 + 非纯重复字
     */
    private boolean isValidPoemLine(String content, String keyword) {
        if (content == null || content.isBlank()) return false;
        String trimmed = content.trim();
        if (keyword == null || !trimmed.contains(keyword)) return false;
        if (trimmed.length() < 5) return false;
        // 中文字符数 >= 2
        long chineseCount = trimmed.codePoints().filter(c -> c >= 0x4E00 && c <= 0x9FFF).count();
        if (chineseCount < 2) return false;
        // 不能是纯重复字（如"花花花花花"）
        if (trimmed.codePoints().distinct().count() == 1) return false;
        return true;
    }

    private String getRandomKeyword() {
        return KEYWORDS.get(new Random().nextInt(KEYWORDS.size()));
    }
}
