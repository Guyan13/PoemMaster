package com.poemaster.service.poetry.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.poemaster.dto.poetry.*;
import com.poemaster.service.poetry.FlowerCommandMatchService;
import com.poemaster.service.poetry.FlowerCommandRoomService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlowerCommandMatchServiceImpl implements FlowerCommandMatchService {

    private final StringRedisTemplate redisTemplate;
    private final FlowerCommandRoomService roomService;
    private final ObjectMapper objectMapper;

    private static final String MATCH_QUEUE_PREFIX = "poem:match:queue:";
    private static final String MATCH_USER_PREFIX = "poem:match:user:";
    private static final long MATCH_TIMEOUT_SECONDS = 60;
    private static final List<String> FALLBACK_KEYWORDS = List.of("花", "月", "春", "风", "山", "水", "雨", "秋", "雪");

    @Override
    public MatchResponse startMatch(Long userId, String keyword, String mode) {
        String userKey = MATCH_USER_PREFIX + userId;
        String existing = redisTemplate.opsForValue().get(userKey);
        if (existing != null) {
            MatchUserState state = parseState(existing);
            if (state != null && "matching".equals(state.getStatus())) {
                return buildResponse(state, userId);
            }
        }

        String matchId = "match-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        // 全员混排：不再按关键字分组，所有人进入同一个匹配池
        String queueKey = MATCH_QUEUE_PREFIX + "all:" + mode;

        redisTemplate.opsForZSet().add(queueKey, userId.toString(), System.currentTimeMillis());

        MatchUserState state = new MatchUserState(matchId, userId, keyword, mode, "matching", System.currentTimeMillis(), null);
        redisTemplate.opsForValue().set(userKey, serialize(state), MATCH_TIMEOUT_SECONDS + 30, TimeUnit.SECONDS);

        tryMatch(keyword, mode);

        existing = redisTemplate.opsForValue().get(userKey);
        if (existing != null) {
            state = parseState(existing);
        }

        return buildResponse(state, userId);
    }

    @Override
    public MatchResponse getMatchStatus(Long userId, String matchId) {
        String userKey = MATCH_USER_PREFIX + userId;
        String existing = redisTemplate.opsForValue().get(userKey);
        if (existing == null) {
            return buildTimeoutResponse(matchId, userId);
        }

        MatchUserState state = parseState(existing);
        if (state == null || !matchId.equals(state.getMatchId())) {
            return buildTimeoutResponse(matchId, userId);
        }

        if ("matched".equals(state.getStatus())) {
            return buildMatchedFromState(state, userId);
        }

        long elapsedSeconds = (System.currentTimeMillis() - state.getTimestamp()) / 1000;
        if (elapsedSeconds > MATCH_TIMEOUT_SECONDS) {
            cancelMatch(userId, matchId);
            return buildTimeoutResponse(matchId, userId);
        }

        return tryMatchAndBuild(state, elapsedSeconds, userId);
    }

    private MatchResponse tryMatchAndBuild(MatchUserState state, long elapsedSeconds, Long userId) {
        tryMatch(state.getKeyword(), state.getMode());

        String existing = redisTemplate.opsForValue().get(MATCH_USER_PREFIX + userId);
        if (existing != null) {
            MatchUserState newState = parseState(existing);
            if (newState != null && "matched".equals(newState.getStatus())) {
                return buildMatchedFromState(newState, userId);
            }
        }

        return buildMatchingResponse(state, elapsedSeconds, userId);
    }

    private MatchResponse buildMatchedFromState(MatchUserState state, Long userId) {
        RoomResponse room = roomService.getRoomState(userId, state.getRoomId());
        return buildMatchedResponse(state, room, userId);
    }

    @Override
    public void cancelMatch(Long userId, String matchId) {
        String userKey = MATCH_USER_PREFIX + userId;
        String existing = redisTemplate.opsForValue().get(userKey);
        if (existing != null) {
            MatchUserState state = parseState(existing);
            if (state != null && matchId.equals(state.getMatchId())) {
                String queueKey = MATCH_QUEUE_PREFIX + "all:" + state.getMode();
                redisTemplate.opsForZSet().remove(queueKey, userId.toString());
                redisTemplate.delete(userKey);
                log.info("用户取消匹配: userId={}, matchId={}", userId, matchId);
            }
        }
    }

    private void tryMatch(String keyword, String mode) {
        if ("duel".equals(mode)) {
            tryMatchDuel(keyword, mode);
        } else if ("battle_royale".equals(mode)) {
            tryMatchBattleRoyale(keyword, mode);
        }
    }

    private void tryMatchDuel(String keyword, String mode) {
        String queueKey = MATCH_QUEUE_PREFIX + "all:" + mode;
        String lockKey = queueKey + ":lock";
        // 分布式锁：同一时间只允许一个线程匹配
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 3, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(locked)) return;
        try {
            Long count = redisTemplate.opsForZSet().size(queueKey);
            if (count == null || count < 2) {
                return;
            }
            Set<String> members = redisTemplate.opsForZSet().range(queueKey, 0, 1);
            if (members == null || members.size() < 2) {
                return;
            }
            createRoomAndMatch(new ArrayList<>(members), keyword, mode);
        } finally {
            redisTemplate.delete(lockKey);
        }
    }

    private void tryMatchBattleRoyale(String keyword, String mode) {
        String queueKey = MATCH_QUEUE_PREFIX + "all:" + mode;
        String lockKey = queueKey + ":lock";
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 3, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(locked)) return;
        try {
            Long count = redisTemplate.opsForZSet().size(queueKey);
            if (count == null || count < 2) {
                return;
            }
            int take = (int) Math.min(count, 10);
            Set<String> members = redisTemplate.opsForZSet().range(queueKey, 0, take - 1);
            if (members == null || members.size() < 3) {
                return;
            }
            createRoomAndMatch(new ArrayList<>(members), keyword, mode);
        } finally {
            redisTemplate.delete(lockKey);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    protected void createRoomAndMatch(List<String> memberIds, String keyword, String mode) {
        List<Long> userIds = memberIds.stream().map(Long::parseLong).collect(Collectors.toList());
        Long hostId = userIds.get(0);

        RoomCreateRequest request = new RoomCreateRequest();
        request.setKeyword(keyword);
        request.setMode(mode);
        request.setMaxPlayers("duel".equals(mode) ? 2 : 10);

        RoomResponse room = roomService.createRoom(hostId, request);
        for (int i = 1; i < userIds.size(); i++) {
            roomService.joinRoom(userIds.get(i), room.getRoomId());
        }

        for (Long userId : userIds) {
            String userKey = MATCH_USER_PREFIX + userId;
            String existing = redisTemplate.opsForValue().get(userKey);
            if (existing != null) {
                MatchUserState state = parseState(existing);
                if (state != null) {
                    state.setStatus("matched");
                    state.setRoomId(room.getRoomId());
                    redisTemplate.opsForValue().set(userKey, serialize(state), 300, TimeUnit.SECONDS);
                }
            }
            String queueKey = MATCH_QUEUE_PREFIX + "all:" + mode;
            redisTemplate.opsForZSet().remove(queueKey, userId.toString());
        }

        log.info("匹配成功: keyword={}, mode={}, roomId={}, players={}", keyword, mode, room.getRoomId(), userIds.size());
    }

    @SneakyThrows
    private String serialize(MatchUserState state) {
        return objectMapper.writeValueAsString(state);
    }

    private MatchUserState parseState(String json) {
        try {
            return objectMapper.readValue(json, MatchUserState.class);
        } catch (Exception e) {
            log.warn("解析匹配状态失败: {}", json, e);
            return null;
        }
    }

    private MatchResponse buildResponse(MatchUserState state, Long userId) {
        if (state == null) {
            return buildTimeoutResponse(null, userId);
        }
        if ("matched".equals(state.getStatus())) {
            RoomResponse room = roomService.getRoomState(userId, state.getRoomId());
            return buildMatchedResponse(state, room, userId);
        }
        long elapsedSeconds = (System.currentTimeMillis() - state.getTimestamp()) / 1000;
        return buildMatchingResponse(state, elapsedSeconds, userId);
    }

    private MatchResponse buildMatchedResponse(MatchUserState state, RoomResponse room, Long userId) {
        MatchResponse response = new MatchResponse();
        response.setMatchId(state.getMatchId());
        response.setRoomId(room.getRoomId());
        response.setKeyword(room.getKeyword());
        response.setRequestedKeyword(room.getKeyword());
        response.setMode(room.getMode());
        response.setStatus("matched");
        response.setPhase("waiting");
        response.setProgress(100);
        response.setElapsedSeconds(0);
        response.setExpanded(false);
        response.setPlayers(room.getPlayers());
        response.setCurrentUserId(userId);
        return response;
    }

    private MatchResponse buildMatchingResponse(MatchUserState state, long elapsedSeconds, Long userId) {
        MatchResponse response = new MatchResponse();
        response.setMatchId(state.getMatchId());
        response.setKeyword(state.getKeyword());
        response.setRequestedKeyword(state.getKeyword());
        response.setMode(state.getMode());
        response.setStatus("matching");
        response.setPhase("matching");
        response.setProgress((int) Math.min(100, elapsedSeconds * 100 / MATCH_TIMEOUT_SECONDS));
        response.setElapsedSeconds((int) elapsedSeconds);
        response.setExpanded(false);
        response.setCurrentUserId(userId);
        return response;
    }

    private MatchResponse buildTimeoutResponse(String matchId, Long userId) {
        MatchResponse response = new MatchResponse();
        response.setMatchId(matchId);
        response.setStatus("timeout");
        response.setPhase("timeout");
        response.setProgress(100);
        response.setCurrentUserId(userId);
        return response;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    private static class MatchUserState {
        private String matchId;
        private Long userId;
        private String keyword;
        private String mode;
        private String status;
        private Long timestamp;
        private Long roomId;
    }
}
