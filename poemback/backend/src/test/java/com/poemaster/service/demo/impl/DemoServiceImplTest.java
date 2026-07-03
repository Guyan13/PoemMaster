package com.poemaster.service.demo.impl;

import com.poemaster.dto.demo.DemoOverviewResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DemoServiceImplTest {

    @InjectMocks
    private DemoServiceImpl demoService;

    @Test
    void getOverview_success() {
        DemoOverviewResponse response = demoService.getOverview();

        assertNotNull(response);
        assertTrue(response.isDemo());
        assertNotNull(response.getUserInfo());
        assertNotNull(response.getUserInfo().getNickname());
        assertNotNull(response.getLearningPlans());
        assertFalse(response.getLearningPlans().isEmpty());
        assertNotNull(response.getAchievements());
        assertNotNull(response.getPointLogs());
        assertNotNull(response.getCreations());
        assertNotNull(response.getLevelRecords());
        assertNotNull(response.getStats());
        assertNotNull(response.getStats().get("reviewCount"));
        assertNotNull(response.getStats().get("mapOwnedCount"));
        assertNotNull(response.getStats().get("certificateCount"));
    }
}
