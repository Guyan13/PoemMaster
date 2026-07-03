package com.poemaster.service.achievement.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.achievement.AchievementResponse;
import com.poemaster.dto.achievement.AchievementSummaryResponse;
import com.poemaster.entity.achievement.Achievement;
import com.poemaster.entity.achievement.UserAchievement;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.achievement.AchievementMapper;
import com.poemaster.mapper.achievement.UserAchievementMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AchievementServiceImplTest {

    @Mock
    private AchievementMapper achievementMapper;

    @Mock
    private UserAchievementMapper userAchievementMapper;

    @InjectMocks
    private AchievementServiceImpl achievementService;

    @Test
    void listUserAchievements_success() {
        Achievement a1 = new Achievement();
        a1.setId(1L);
        a1.setCode("FIRST_POST");
        a1.setName("初出茅庐");
        a1.setPoints(10);

        Achievement a2 = new Achievement();
        a2.setId(2L);
        a2.setCode("MASTER");
        a2.setName("诗词大师");
        a2.setPoints(100);

        when(achievementMapper.selectList(null)).thenReturn(List.of(a1, a2));
        when(userAchievementMapper.selectAchievementIdsByUserId(1L)).thenReturn(List.of(1L));

        UserAchievement ua = new UserAchievement();
        ua.setAchievementId(1L);
        ua.setGrantedAt(LocalDateTime.now());
        when(userAchievementMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(ua);

        List<AchievementResponse> result = achievementService.listUserAchievements(1L);

        assertEquals(2, result.size());
        assertTrue(result.get(0).getObtained());
        assertFalse(result.get(1).getObtained());
    }

    @Test
    void getSummary_success() {
        Achievement a1 = new Achievement();
        a1.setId(1L);
        a1.setCode("FIRST_POST");
        a1.setName("初出茅庐");
        a1.setPoints(10);

        Achievement a2 = new Achievement();
        a2.setId(2L);
        a2.setCode("MASTER");
        a2.setName("诗词大师");
        a2.setPoints(100);

        when(achievementMapper.selectList(null)).thenReturn(List.of(a1, a2));
        when(userAchievementMapper.selectAchievementIdsByUserId(1L)).thenReturn(List.of(1L));

        UserAchievement ua = new UserAchievement();
        ua.setAchievementId(1L);
        ua.setGrantedAt(LocalDateTime.now());
        when(userAchievementMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(ua);

        AchievementSummaryResponse summary = achievementService.getSummary(1L);

        assertEquals(2, summary.getTotal());
        assertEquals(1, summary.getObtained());
        assertEquals(10, summary.getTotalPoints());
        assertNotNull(summary.getLatest());
    }

    @Test
    void grantAchievement_success() {
        Achievement achievement = new Achievement();
        achievement.setId(1L);
        achievement.setCode("FIRST_POST");

        when(achievementMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(achievement);
        when(userAchievementMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        achievementService.grantAchievement(1L, "FIRST_POST");

        verify(userAchievementMapper).insert(any(UserAchievement.class));
    }

    @Test
    void grantAchievement_notFound_throws404() {
        when(achievementMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> achievementService.grantAchievement(1L, "UNKNOWN"));
        assertEquals(404, ex.getCode());
    }

    @Test
    void grantAchievement_alreadyGranted_throws409() {
        Achievement achievement = new Achievement();
        achievement.setId(1L);
        achievement.setCode("FIRST_POST");

        when(achievementMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(achievement);
        when(userAchievementMapper.selectOne(any(LambdaQueryWrapper.class)))
                .thenReturn(new UserAchievement());

        BusinessException ex = assertThrows(BusinessException.class,
                () -> achievementService.grantAchievement(1L, "FIRST_POST"));
        assertEquals(409, ex.getCode());
    }
}
