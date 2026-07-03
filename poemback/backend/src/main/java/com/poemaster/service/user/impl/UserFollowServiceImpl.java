package com.poemaster.service.user.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.user.FollowResponse;
import com.poemaster.entity.user.User;
import com.poemaster.entity.user.UserFollow;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.user.UserFollowMapper;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.notification.NotificationEventService;
import com.poemaster.service.user.UserFollowService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 用户关注服务实现。
 */
@Service
@RequiredArgsConstructor
public class UserFollowServiceImpl implements UserFollowService {

    private final UserFollowMapper userFollowMapper;
    private final UserMapper userMapper;
    private final NotificationEventService notificationEventService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void follow(Long followerId, Long followingId) {
        if (followerId.equals(followingId)) {
            throw new BusinessException(400, "不能关注自己");
        }

        UserFollow exist = userFollowMapper.selectOne(
                new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getFollowerId, followerId)
                        .eq(UserFollow::getFollowingId, followingId));
        if (exist != null) {
            throw new BusinessException(409, "已关注该用户");
        }

        UserFollow follow = new UserFollow();
        follow.setFollowerId(followerId);
        follow.setFollowingId(followingId);
        userFollowMapper.insert(follow);

        notificationEventService.onFollow(followerId, followingId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfollow(Long followerId, Long followingId) {
        UserFollow exist = userFollowMapper.selectOne(
                new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getFollowerId, followerId)
                        .eq(UserFollow::getFollowingId, followingId));
        if (exist == null) {
            return; // 未关注，幂等
        }
        userFollowMapper.deleteById(exist.getId());
    }

    @Override
    public PageResult<FollowResponse> listFollowers(Long userId, int page, int size) {
        LambdaQueryWrapper<UserFollow> wrapper = new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowingId, userId)
                .orderByDesc(UserFollow::getCreatedAt);

        Page<UserFollow> resultPage = userFollowMapper.selectPage(new Page<>(page, size), wrapper);
        return enrichAndBuild(resultPage, page, size, true);
    }

    @Override
    public PageResult<FollowResponse> listFollowing(Long userId, int page, int size) {
        LambdaQueryWrapper<UserFollow> wrapper = new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, userId)
                .orderByDesc(UserFollow::getCreatedAt);

        Page<UserFollow> resultPage = userFollowMapper.selectPage(new Page<>(page, size), wrapper);
        return enrichAndBuild(resultPage, page, size, false);
    }

    @Override
    public boolean isFollowing(Long followerId, Long followingId) {
        return userFollowMapper.selectOne(
                new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getFollowerId, followerId)
                        .eq(UserFollow::getFollowingId, followingId)) != null;
    }

    private PageResult<FollowResponse> enrichAndBuild(Page<UserFollow> resultPage, int page, int size, boolean isFollowerList) {
        List<UserFollow> records = resultPage.getRecords();
        if (records.isEmpty()) {
            return PageResult.of(Collections.emptyList(), resultPage.getTotal(), page, size);
        }

        List<Long> userIds = records.stream()
                .map(f -> isFollowerList ? f.getFollowerId() : f.getFollowingId())
                .distinct()
                .toList();

        Map<Long, User> userMap = userIds.isEmpty() ? Map.of()
                : userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        List<FollowResponse> list = records.stream().map(f -> {
            Long uid = isFollowerList ? f.getFollowerId() : f.getFollowingId();
            User user = userMap.get(uid);
            FollowResponse resp = new FollowResponse();
            resp.setUserId(uid);
            if (user != null) {
                resp.setNickname(user.getNickname());
                resp.setAvatarUrl(user.getAvatarUrl());
                resp.setLevel(user.getLevel());
            }
            resp.setFollowedAt(f.getCreatedAt());
            return resp;
        }).toList();

        return PageResult.of(list, resultPage.getTotal(), page, size);
    }
}
