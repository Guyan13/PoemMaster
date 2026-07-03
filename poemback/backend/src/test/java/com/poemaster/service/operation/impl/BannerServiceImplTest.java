package com.poemaster.service.operation.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.operation.BannerResponse;
import com.poemaster.entity.operation.Banner;
import com.poemaster.mapper.operation.BannerMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BannerServiceImplTest {

    @Mock
    private BannerMapper bannerMapper;

    @InjectMocks
    private BannerServiceImpl bannerService;

    @Test
    void getActiveBanners_withPosition_returnsFilteredList() {
        Banner b = new Banner();
        b.setId(1L);
        b.setTitle("端午节活动");
        b.setImageUrl("http://example.com/banner1.jpg");
        b.setLinkUrl("/activity/dragon-boat");
        b.setPosition("home");
        b.setSortOrder(1);
        b.setStatus(1);
        b.setStartTime(LocalDateTime.now().minusDays(1));
        b.setEndTime(LocalDateTime.now().plusDays(7));

        when(bannerMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(b));

        List<BannerResponse> result = bannerService.getActiveBanners("home");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("端午节活动", result.get(0).getTitle());
        assertEquals("home", result.get(0).getPosition());
    }

    @Test
    void getActiveBanners_noPosition_returnsAllActive() {
        Banner b1 = new Banner();
        b1.setId(1L);
        b1.setTitle("Banner1");
        b1.setPosition("home");
        b1.setStatus(1);
        b1.setStartTime(LocalDateTime.now().minusDays(1));
        b1.setEndTime(LocalDateTime.now().plusDays(7));

        Banner b2 = new Banner();
        b2.setId(2L);
        b2.setTitle("Banner2");
        b2.setPosition("profile");
        b2.setStatus(1);
        b2.setStartTime(LocalDateTime.now().minusDays(1));
        b2.setEndTime(LocalDateTime.now().plusDays(7));

        when(bannerMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(b1, b2));

        List<BannerResponse> result = bannerService.getActiveBanners(null);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void getActiveBanners_emptyResult_returnsEmptyList() {
        when(bannerMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        List<BannerResponse> result = bannerService.getActiveBanners("home");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
