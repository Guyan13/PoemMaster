package com.poemaster.service.admin.impl;

import com.poemaster.dto.admin.DashboardStats;
import com.poemaster.dto.admin.TrendData;
import com.poemaster.entity.contest.ContestDuel;
import com.poemaster.entity.contest.ContestRegistration;
import com.poemaster.entity.interaction.Post;
import com.poemaster.entity.poetry.PoetryCreation;
import com.poemaster.entity.user.User;
import com.poemaster.mapper.contest.ContestDuelMapper;
import com.poemaster.mapper.contest.ContestMapper;
import com.poemaster.mapper.contest.ContestRegistrationMapper;
import com.poemaster.mapper.interaction.CommentMapper;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.mapper.poetry.PoetryCreationMapper;
import com.poemaster.mapper.user.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PostMapper postMapper;

    @Mock
    private CommentMapper commentMapper;

    @Mock
    private PoetryCreationMapper poetryCreationMapper;

    @Mock
    private ContestMapper contestMapper;

    @Mock
    private ContestRegistrationMapper registrationMapper;

    @Mock
    private ContestDuelMapper duelMapper;

    @InjectMocks
    private DashboardServiceImpl dashboardService;

    @Test
    void getOverview_returnsAllStats() {
        when(userMapper.selectCount(any())).thenReturn(100L);
        when(postMapper.selectCount(any())).thenReturn(50L);
        when(poetryCreationMapper.selectCount(any())).thenReturn(30L);
        when(contestMapper.selectCount(null)).thenReturn(5L);
        when(duelMapper.selectCount(any())).thenReturn(10L);

        DashboardStats stats = dashboardService.getOverview();

        assertNotNull(stats);
        assertEquals(100L, stats.getTotalUsers());
        assertEquals(50L, stats.getTotalPosts());
        assertEquals(30L, stats.getTotalCreations());
        assertEquals(5L, stats.getTotalContests());
        assertEquals(10L, stats.getTotalDuels());
    }

    @Test
    void getUserGrowthTrend_returnsListOfTrendData() {
        when(userMapper.selectCount(any())).thenReturn(5L);

        List<TrendData> trend = dashboardService.getUserGrowthTrend(3);

        assertEquals(3, trend.size());
        assertNotNull(trend.get(0).getDate());
        assertEquals(5L, trend.get(0).getCount());
    }

    @Test
    void getPostTrend_returnsListOfTrendData() {
        when(postMapper.selectCount(any())).thenReturn(10L);

        List<TrendData> trend = dashboardService.getPostTrend(7);

        assertEquals(7, trend.size());
        assertEquals(10L, trend.get(0).getCount());
    }

    @Test
    void getContestTrend_returnsListOfTrendData() {
        when(registrationMapper.selectCount(any())).thenReturn(20L);

        List<TrendData> trend = dashboardService.getContestTrend(7);

        assertEquals(7, trend.size());
        assertEquals(20L, trend.get(0).getCount());
    }
}
