package com.poemaster.service.level.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.level.LeaderboardEntryResponse;
import com.poemaster.entity.user.User;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.metrics.CacheMetrics;
import com.poemaster.service.level.LeaderboardService;
import com.poemaster.util.CacheKeyBuilder;
import com.poemaster.util.RedisCacheHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 过级排行榜服务实现。
 *
 * <p>查询策略：
 * <ul>
 *   <li>优先读 Redis 缓存（key = ranking:{levelType}，TTL 5 分钟）</li>
 *   <li>缓存未命中则查 poemaster_user 表，按对应 level 字段降序取 Top N</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class LeaderboardServiceImpl implements LeaderboardService {

    private final UserMapper userMapper;
    private final RedisCacheHelper redisCacheHelper;
    private final CacheMetrics cacheMetrics;

    private static final long CACHE_TTL_MINUTES = 5;
    private static final int MAX_LIMIT = 100;

    @Override
    public List<LeaderboardEntryResponse> getLeaderboard(String levelType, int limit) {
        if (limit <= 0) {
            limit = 50;
        }
        if (limit > MAX_LIMIT) {
            limit = MAX_LIMIT;
        }

        String cacheKey = CacheKeyBuilder.ranking(levelType);
        long accessStart = System.currentTimeMillis();
        List<LeaderboardEntryResponse> cached = redisCacheHelper.getList(cacheKey, LeaderboardEntryResponse.class);
        if (cached != null) {
            if (cached.isEmpty() || CacheKeyBuilder.isNullValue(cached.get(0))) {
                cacheMetrics.recordPenetrationBlocked("ranking");
                cacheMetrics.recordAccessTime("ranking", System.currentTimeMillis() - accessStart);
                return Collections.emptyList();
            }
            cacheMetrics.recordHit("ranking");
            cacheMetrics.recordAccessTime("ranking", System.currentTimeMillis() - accessStart);
            return cached;
        }

        cacheMetrics.recordMiss("ranking");
        List<LeaderboardEntryResponse> result = queryFromDb(levelType, limit);
        if (result.isEmpty()) {
            redisCacheHelper.setList(cacheKey,
                    Collections.singletonList(new LeaderboardEntryResponse()),
                    1, TimeUnit.MINUTES);
        } else {
            redisCacheHelper.setList(cacheKey, result, CACHE_TTL_MINUTES, TimeUnit.MINUTES);
        }
        cacheMetrics.recordAccessTime("ranking", System.currentTimeMillis() - accessStart);
        return result;
    }

    private List<LeaderboardEntryResponse> queryFromDb(String levelType, int limit) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(User::getDeleted, 0)
                .orderByDesc(User::getTotalPoints);

        Page<User> page = userMapper.selectPage(new Page<>(1, limit), wrapper);
        List<User> users = page.getRecords();

        int rank = 1;
        List<LeaderboardEntryResponse> list = new java.util.ArrayList<>();
        for (User user : users) {
            LeaderboardEntryResponse entry = new LeaderboardEntryResponse();
            entry.setRank(rank++);
            entry.setUserId(user.getId());
            entry.setNickname(user.getNickname());
            entry.setAvatarUrl(user.getAvatarUrl());
            entry.setLevel("international".equals(levelType)
                    ? user.getInternationalLevel()
                    : user.getProfessionalLevel());
            entry.setTotalPoints(user.getTotalPoints() == null ? 0 : user.getTotalPoints());
            list.add(entry);
        }
        return list;
    }
}
