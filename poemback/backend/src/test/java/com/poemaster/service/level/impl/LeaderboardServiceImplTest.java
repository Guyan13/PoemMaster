package com.poemaster.service.level.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.level.LeaderboardEntryResponse;
import com.poemaster.entity.user.User;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.metrics.CacheMetrics;
import com.poemaster.util.CacheKeyBuilder;
import com.poemaster.util.RedisCacheHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaderboardServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private RedisCacheHelper redisCacheHelper;

    @Mock
    private CacheMetrics cacheMetrics;

    @InjectMocks
    private LeaderboardServiceImpl leaderboardService;

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        user1 = new User();
        user1.setId(1L);
        user1.setNickname("User1");
        user1.setAvatarUrl("http://a.com/1.jpg");
        user1.setProfessionalLevel(8);
        user1.setInternationalLevel(5);

        user2 = new User();
        user2.setId(2L);
        user2.setNickname("User2");
        user2.setAvatarUrl("http://a.com/2.jpg");
        user2.setProfessionalLevel(6);
        user2.setInternationalLevel(9);
    }

    @Test
    void getLeaderboard_professional_cacheMiss_returnsFromDb() {
        when(redisCacheHelper.getList(CacheKeyBuilder.ranking("professional"), LeaderboardEntryResponse.class))
                .thenReturn(null);
        when(userMapper.selectPage(any(Page.class), any()))
                .thenReturn(new Page<>(1, 10).setRecords(List.of(user1, user2)));

        List<LeaderboardEntryResponse> result = leaderboardService.getLeaderboard("professional", 10);

        assertEquals(2, result.size());
        assertEquals(1, result.get(0).getRank());
        assertEquals(1L, result.get(0).getUserId());
        assertEquals(8, result.get(0).getLevel());
        assertEquals(2, result.get(1).getRank());
        assertEquals(6, result.get(1).getLevel());

        verify(redisCacheHelper).setList(eq(CacheKeyBuilder.ranking("professional")), eq(result), eq(5L), any());
    }

    @Test
    void getLeaderboard_international_cacheMiss_returnsFromDb() {
        when(redisCacheHelper.getList(CacheKeyBuilder.ranking("international"), LeaderboardEntryResponse.class))
                .thenReturn(null);
        when(userMapper.selectPage(any(Page.class), any()))
                .thenReturn(new Page<>(1, 10).setRecords(List.of(user2, user1)));

        List<LeaderboardEntryResponse> result = leaderboardService.getLeaderboard("international", 10);

        assertEquals(2, result.size());
        assertEquals(9, result.get(0).getLevel());
        assertEquals(5, result.get(1).getLevel());

        verify(redisCacheHelper).setList(eq(CacheKeyBuilder.ranking("international")), eq(result), eq(5L), any());
    }

    @Test
    void getLeaderboard_cacheHit_returnsCached() {
        LeaderboardEntryResponse cached = new LeaderboardEntryResponse();
        cached.setRank(1);
        cached.setUserId(99L);
        cached.setLevel(10);

        when(redisCacheHelper.getList(CacheKeyBuilder.ranking("professional"), LeaderboardEntryResponse.class))
                .thenReturn(List.of(cached));

        List<LeaderboardEntryResponse> result = leaderboardService.getLeaderboard("professional", 10);

        assertEquals(1, result.size());
        assertEquals(99L, result.get(0).getUserId());
        verify(userMapper, never()).selectPage(any(), any());
    }

    @Test
    void getLeaderboard_emptyDb_returnsEmptyList() {
        when(redisCacheHelper.getList(anyString(), eq(LeaderboardEntryResponse.class)))
                .thenReturn(null);
        when(userMapper.selectPage(any(Page.class), any()))
                .thenReturn(new Page<>(1, 10).setRecords(Collections.emptyList()));

        List<LeaderboardEntryResponse> result = leaderboardService.getLeaderboard("professional", 10);

        assertTrue(result.isEmpty());
    }

    @Test
    void getLeaderboard_limitNegative_defaultsTo50() {
        when(redisCacheHelper.getList(anyString(), eq(LeaderboardEntryResponse.class)))
                .thenReturn(null);
        when(userMapper.selectPage(any(Page.class), any()))
                .thenReturn(new Page<>(1, 50).setRecords(Collections.emptyList()));

        leaderboardService.getLeaderboard("professional", -1);

        ArgumentCaptor<Page<User>> pageCaptor = ArgumentCaptor.forClass(Page.class);
        verify(userMapper).selectPage(pageCaptor.capture(), any());
        assertEquals(50L, pageCaptor.getValue().getSize());
    }

    @Test
    void getLeaderboard_limitExceedsMax_capsTo100() {
        when(redisCacheHelper.getList(anyString(), eq(LeaderboardEntryResponse.class)))
                .thenReturn(null);
        when(userMapper.selectPage(any(Page.class), any()))
                .thenReturn(new Page<>(1, 100).setRecords(Collections.emptyList()));

        leaderboardService.getLeaderboard("professional", 200);

        ArgumentCaptor<Page<User>> pageCaptor = ArgumentCaptor.forClass(Page.class);
        verify(userMapper).selectPage(pageCaptor.capture(), any());
        assertEquals(100L, pageCaptor.getValue().getSize());
    }
}
