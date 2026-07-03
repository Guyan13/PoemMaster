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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserFollowServiceImplTest {

    @Mock
    private UserFollowMapper userFollowMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private NotificationEventService notificationEventService;

    @InjectMocks
    private UserFollowServiceImpl userFollowService;

    @Test
    void follow_success() {
        when(userFollowMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(userFollowMapper.insert(any(UserFollow.class))).thenAnswer(inv -> {
            UserFollow f = inv.getArgument(0);
            f.setId(100L);
            return 1;
        });

        assertDoesNotThrow(() -> userFollowService.follow(1L, 2L));
        verify(userFollowMapper).insert(any(UserFollow.class));
    }

    @Test
    void follow_self_throws400() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> userFollowService.follow(1L, 1L));
        assertEquals(400, ex.getCode());
        verify(userFollowMapper, never()).insert(any());
    }

    @Test
    void follow_alreadyFollowing_throws409() {
        UserFollow exist = new UserFollow();
        exist.setId(100L);
        exist.setFollowerId(1L);
        exist.setFollowingId(2L);
        when(userFollowMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(exist);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> userFollowService.follow(1L, 2L));
        assertEquals(409, ex.getCode());
        verify(userFollowMapper, never()).insert(any());
    }

    @Test
    void unfollow_success() {
        UserFollow exist = new UserFollow();
        exist.setId(100L);
        exist.setFollowerId(1L);
        exist.setFollowingId(2L);
        when(userFollowMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(exist);

        userFollowService.unfollow(1L, 2L);

        verify(userFollowMapper).deleteById(100L);
    }

    @Test
    void unfollow_notFollowing_idempotent() {
        when(userFollowMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        assertDoesNotThrow(() -> userFollowService.unfollow(1L, 2L));
        verify(userFollowMapper, never()).deleteById(any(Long.class));
    }

    @Test
    void listFollowers_success() {
        UserFollow f1 = new UserFollow();
        f1.setId(1L);
        f1.setFollowerId(10L);
        f1.setFollowingId(1L);
        f1.setCreatedAt(LocalDateTime.now());

        Page<UserFollow> pageResult = new Page<>(1, 10);
        pageResult.setRecords(List.of(f1));
        pageResult.setTotal(1);

        User follower = new User();
        follower.setId(10L);
        follower.setNickname("粉丝A");
        follower.setAvatarUrl("http://avatar/10");
        follower.setLevel(3);

        when(userFollowMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(pageResult);
        when(userMapper.selectBatchIds(anyList())).thenReturn(List.of(follower));

        PageResult<FollowResponse> result = userFollowService.listFollowers(1L, 1, 10);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getList().size());
        FollowResponse resp = result.getList().get(0);
        assertEquals(10L, resp.getUserId());
        assertEquals("粉丝A", resp.getNickname());
        assertEquals(3, resp.getLevel());
    }

    @Test
    void listFollowers_empty() {
        Page<UserFollow> pageResult = new Page<>(1, 10);
        pageResult.setRecords(Collections.emptyList());
        pageResult.setTotal(0);

        when(userFollowMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(pageResult);

        PageResult<FollowResponse> result = userFollowService.listFollowers(1L, 1, 10);

        assertNotNull(result);
        assertTrue(result.getList().isEmpty());
        assertEquals(0, result.getTotal());
        verify(userMapper, never()).selectBatchIds(anyList());
    }

    @Test
    void listFollowing_success() {
        UserFollow f1 = new UserFollow();
        f1.setId(2L);
        f1.setFollowerId(1L);
        f1.setFollowingId(20L);
        f1.setCreatedAt(LocalDateTime.now());

        Page<UserFollow> pageResult = new Page<>(1, 10);
        pageResult.setRecords(List.of(f1));
        pageResult.setTotal(1);

        User following = new User();
        following.setId(20L);
        following.setNickname("关注A");
        following.setAvatarUrl("http://avatar/20");
        following.setLevel(5);

        when(userFollowMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(pageResult);
        when(userMapper.selectBatchIds(anyList())).thenReturn(List.of(following));

        PageResult<FollowResponse> result = userFollowService.listFollowing(1L, 1, 10);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getList().size());
        FollowResponse resp = result.getList().get(0);
        assertEquals(20L, resp.getUserId());
        assertEquals("关注A", resp.getNickname());
        assertEquals(5, resp.getLevel());
    }

    @Test
    void isFollowing_true() {
        UserFollow exist = new UserFollow();
        exist.setId(1L);
        when(userFollowMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(exist);

        assertTrue(userFollowService.isFollowing(1L, 2L));
    }

    @Test
    void isFollowing_false() {
        when(userFollowMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        assertFalse(userFollowService.isFollowing(1L, 2L));
    }
}
