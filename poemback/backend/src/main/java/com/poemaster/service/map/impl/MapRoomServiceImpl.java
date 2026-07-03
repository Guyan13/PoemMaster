package com.poemaster.service.map.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.poemaster.dto.map.MapRoomCreateRequest;
import com.poemaster.entity.map.TeamMember;
import com.poemaster.mapper.map.TeamMapper;
import com.poemaster.mapper.map.TeamMemberMapper;
import com.poemaster.service.map.MapRoomService;
import com.poemaster.util.RedisCacheHelper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class MapRoomServiceImpl implements MapRoomService {

    private static final String QUEUE_PREFIX = "poem:map:queue:";
    private static final String USER_PREFIX = "poem:map:user:";
    private static final String ROOM_PREFIX = "poem:map:room:";
    private static final long MATCH_TIMEOUT_SECONDS = 120;
    private static final long ROOM_TTL_HOURS = 2;
    private static final int MIN_PLAYERS = 2;

    private final StringRedisTemplate stringRedisTemplate;
    private final RedisCacheHelper redisCacheHelper;
    private final ObjectMapper objectMapper;
    private final TeamMapper teamMapper;
    private final TeamMemberMapper teamMemberMapper;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    private static class MatchState {
        private String matchId;
        private Long userId;
        private String mode;
        private String status;
        private String roomId;
        private Long timestamp;
    }

    @Override
    public Map<String, Object> createRoom(Long userId, MapRoomCreateRequest request) {
        // 退出匹配
        if ("quit".equals(request.getMode())) {
            String userKey = USER_PREFIX + userId;
            String existing = stringRedisTemplate.opsForValue().get(userKey);
            if (existing != null) {
                MatchState state = parseState(existing);
                if (state != null) {
                    stringRedisTemplate.opsForZSet().remove(QUEUE_PREFIX + "all", userId.toString());
                    stringRedisTemplate.delete(userKey);
                }
            }
            return Map.of("status", "quit");
        }

        // 已有匹配状态：先清理再重新匹配
        String userKey = USER_PREFIX + userId;
        String existing = stringRedisTemplate.opsForValue().get(userKey);
        if (existing != null) {
            MatchState state = parseState(existing);
            if (state != null) {
                stringRedisTemplate.opsForZSet().remove(QUEUE_PREFIX + "all", userId.toString());
                stringRedisTemplate.delete(userKey);
            }
        }

        // 加入匹配队列
        String matchId = "map-" + UUID.randomUUID().toString().substring(0, 8);
        String queueKey = QUEUE_PREFIX + "all";
        stringRedisTemplate.opsForZSet().add(queueKey, userId.toString(), System.currentTimeMillis());

        MatchState state = new MatchState(matchId, userId,
            request.getMode() != null ? request.getMode() : "1v1",
            "matching", null, System.currentTimeMillis());
        stringRedisTemplate.opsForValue().set(userKey, serialize(state), MATCH_TIMEOUT_SECONDS + 30, TimeUnit.SECONDS);

        // 立即尝试匹配
        tryMatch();

        // 读取更新后的状态返回
        String updated = stringRedisTemplate.opsForValue().get(userKey);
        if (updated != null) state = parseState(updated);

        return buildMatchResponse(state, userId);
    }

    private void tryMatch() {
        String lockKey = QUEUE_PREFIX + "all:lock";
        Boolean locked = stringRedisTemplate.opsForValue().setIfAbsent(lockKey, "1", 3, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(locked)) return;
        try {
            String queueKey = QUEUE_PREFIX + "all";
            Long count = stringRedisTemplate.opsForZSet().zCard(queueKey);
            log.info("tryMatch: queue size={}", count);
            if (count == null || count < MIN_PLAYERS) return;

            Set<String> members = stringRedisTemplate.opsForZSet().range(queueKey, 0, MIN_PLAYERS - 1);
            log.info("tryMatch: members={}", members);
            if (members == null || members.size() < MIN_PLAYERS) return;

            createRoomAndMatch(new ArrayList<>(members));
        } finally {
            stringRedisTemplate.delete(lockKey);
        }
    }

    @SneakyThrows
    private void createRoomAndMatch(List<String> memberIdsStr) {
        List<Long> userIds = memberIdsStr.stream().map(Long::parseLong).toList();

        // 创建房间
        String roomId = "mapr-" + UUID.randomUUID().toString().substring(0, 8);
        Map<String, Object> room = new LinkedHashMap<>();
        room.put("roomId", roomId);
        room.put("hostId", userIds.get(0));
        room.put("mode", "1v1");
        room.put("status", "waiting");
        room.put("totalTeams", userIds.size());
        room.put("createdAt", System.currentTimeMillis());

        List<Map<String, Object>> teams = new ArrayList<>();
        for (Long uid : userIds) {
            String teamName = "队伍" + (teams.size() + 1);
            try {
                TeamMember tm = teamMemberMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<TeamMember>()
                        .eq(TeamMember::getUserId, uid));
                if (tm != null && tm.getTeamId() != null) {
                    var team = teamMapper.selectById(tm.getTeamId());
                    if (team != null && team.getName() != null) teamName = team.getName();
                }
            } catch (Exception ignored) {}
            teams.add(new LinkedHashMap<>(Map.of("userId", uid, "name", teamName, "ready", false)));
        }
        room.put("teams", teams);

        String roomKey = ROOM_PREFIX + roomId;
        stringRedisTemplate.opsForValue().set(roomKey, objectMapper.writeValueAsString(room), ROOM_TTL_HOURS, TimeUnit.HOURS);

        // 更新所有用户状态
        for (Long uid : userIds) {
            String userKey = USER_PREFIX + uid;
            String existing = stringRedisTemplate.opsForValue().get(userKey);
            if (existing != null) {
                MatchState state = parseState(existing);
                if (state != null) {
                    state.setStatus("matched");
                    state.setRoomId(roomId);
                    stringRedisTemplate.opsForValue().set(userKey, serialize(state), 300, TimeUnit.SECONDS);
                }
            }
            // 从队列移除
            stringRedisTemplate.opsForZSet().remove(QUEUE_PREFIX + "all", uid.toString());
        }
        log.info("地图匹配成功: roomId={}, players={}", roomId, userIds.size());
    }

    @Override
    public Map<String, Object> getMyRoom(Long userId) {
        String userKey = USER_PREFIX + userId;
        String existing = stringRedisTemplate.opsForValue().get(userKey);
        if (existing == null) return null;

        MatchState state = parseState(existing);
        if (state == null) return null;
        if ("matching".equals(state.getStatus())) {
            // 匹配中：再次尝试匹配
            tryMatch();
            existing = stringRedisTemplate.opsForValue().get(userKey);
            if (existing != null) state = parseState(existing);
            return buildMatchResponse(state, userId);
        }
        if ("matched".equals(state.getStatus())) {
            return getRoomState(state, userId);
        }
        return null;
    }

    @Override
    @SneakyThrows
    public Map<String, Object> readyRoom(Long userId) {
        String userKey = USER_PREFIX + userId;
        String existing = stringRedisTemplate.opsForValue().get(userKey);
        if (existing == null) throw new RuntimeException("未加入房间");

        MatchState state = parseState(existing);
        if (state == null || state.getRoomId() == null) throw new RuntimeException("房间不存在");

        String roomKey = ROOM_PREFIX + state.getRoomId();
        String roomJson = stringRedisTemplate.opsForValue().get(roomKey);
        if (roomJson == null) throw new RuntimeException("房间已过期");

        @SuppressWarnings("unchecked")
        Map<String, Object> room = objectMapper.readValue(roomJson, Map.class);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> teams = (List<Map<String, Object>>) room.getOrDefault("teams", new ArrayList<>());

        for (Map<String, Object> t : teams) {
            if (String.valueOf(userId).equals(String.valueOf(t.get("userId")))) {
                t.put("ready", true);
            }
        }
        room.put("teams", teams);

        boolean allReady = teams.size() >= 2 && teams.stream().allMatch(t -> Boolean.TRUE.equals(t.get("ready")));
        if (allReady) {
            room.put("status", "playing");
            room.put("startedAt", System.currentTimeMillis());
        }
        stringRedisTemplate.opsForValue().set(roomKey, objectMapper.writeValueAsString(room), ROOM_TTL_HOURS, TimeUnit.HOURS);

        return getRoomState(state, userId);
    }

    @SneakyThrows
    private Map<String, Object> getRoomState(MatchState state, Long userId) {
        if (state.getRoomId() == null) return null;
        String roomKey = ROOM_PREFIX + state.getRoomId();
        String roomJson = stringRedisTemplate.opsForValue().get(roomKey);
        if (roomJson == null) return null;
        @SuppressWarnings("unchecked")
        Map<String, Object> room = objectMapper.readValue(roomJson, Map.class);
        room.put("currentUserId", userId);
        return room;
    }

    private Map<String, Object> buildMatchResponse(MatchState state, Long userId) {
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("matchId", state.getMatchId());
        resp.put("userId", userId);
        resp.put("status", state.getStatus());
        resp.put("roomId", state.getRoomId());
        resp.put("mode", state.getMode());
        resp.put("currentUserId", userId);
        if (state.getRoomId() != null && "matched".equals(state.getStatus())) {
            return getRoomState(state, userId);
        }
        return resp;
    }

    @SneakyThrows
    private String serialize(MatchState state) {
        return objectMapper.writeValueAsString(state);
    }

    private MatchState parseState(String json) {
        try {
            return objectMapper.readValue(json, MatchState.class);
        } catch (Exception e) {
            log.warn("解析匹配状态失败: {}", json, e);
            return null;
        }
    }
}
