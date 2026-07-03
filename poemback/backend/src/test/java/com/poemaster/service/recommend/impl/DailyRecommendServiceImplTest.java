package com.poemaster.service.recommend.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.recommend.DailyRecommendResponse;
import com.poemaster.entity.recommend.DailyRecommend;
import com.poemaster.mapper.recommend.DailyRecommendMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DailyRecommendServiceImplTest {

    @Mock
    private DailyRecommendMapper dailyRecommendMapper;

    @InjectMocks
    private DailyRecommendServiceImpl dailyRecommendService;

    @Test
    void getDailyRecommends_withDate_returnsList() {
        DailyRecommend r = new DailyRecommend();
        r.setId(1L);
        r.setPoetryId(100L);
        r.setRecommendType("solar_term");
        r.setRecommendDate(LocalDate.of(2026, 6, 10));
        r.setTitle("夏至推荐");
        r.setDescription("今日夏至，推荐唐诗一首");
        r.setCoverUrl("http://example.com/cover.jpg");
        r.setSortOrder(1);
        r.setStatus(1);

        when(dailyRecommendMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(r));

        List<DailyRecommendResponse> result = dailyRecommendService.getDailyRecommends(LocalDate.of(2026, 6, 10));

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("夏至推荐", result.get(0).getTitle());
        assertEquals("solar_term", result.get(0).getRecommendType());
    }

    @Test
    void getDailyRecommends_nullDate_usesToday() {
        DailyRecommend r = new DailyRecommend();
        r.setId(1L);
        r.setRecommendDate(LocalDate.now());
        r.setTitle("今日推荐");
        r.setStatus(1);

        when(dailyRecommendMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(r));

        List<DailyRecommendResponse> result = dailyRecommendService.getDailyRecommends(null);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void getDailyRecommends_emptyResult_returnsEmptyList() {
        when(dailyRecommendMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        List<DailyRecommendResponse> result = dailyRecommendService.getDailyRecommends(LocalDate.of(2026, 1, 1));

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
