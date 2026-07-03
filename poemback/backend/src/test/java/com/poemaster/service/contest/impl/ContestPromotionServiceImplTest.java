package com.poemaster.service.contest.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.entity.contest.ContestDuel;
import com.poemaster.entity.contest.ContestRegistration;
import com.poemaster.mapper.contest.ContestDuelMapper;
import com.poemaster.mapper.contest.ContestRegistrationMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContestPromotionServiceImplTest {

    @Mock
    private ContestRegistrationMapper registrationMapper;

    @Mock
    private ContestDuelMapper duelMapper;

    @InjectMocks
    private ContestPromotionServiceImpl promotionService;

    @Test
    void promoteFromPreliminary_shouldReturnTopN() {
        ContestRegistration r1 = new ContestRegistration();
        r1.setUserId(1L);
        r1.setScore(100);
        ContestRegistration r2 = new ContestRegistration();
        r2.setUserId(2L);
        r2.setScore(80);

        when(registrationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(r1, r2));

        List<Long> result = promotionService.promoteFromPreliminary(1L, 2);

        assertEquals(2, result.size());
        assertEquals(1L, result.get(0));
        assertEquals(2L, result.get(1));
    }

    @Test
    void promoteFromPreliminary_shouldUseDefaultTopN_whenTopNInvalid() {
        when(registrationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());

        List<Long> result = promotionService.promoteFromPreliminary(1L, 0);

        assertTrue(result.isEmpty());
        verify(registrationMapper).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    void promoteFromSemifinal_shouldReturnWinnersByWinCount() {
        ContestDuel d1 = new ContestDuel();
        d1.setWinnerId(10L);
        ContestDuel d2 = new ContestDuel();
        d2.setWinnerId(10L);
        ContestDuel d3 = new ContestDuel();
        d3.setWinnerId(20L);

        when(duelMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(d1, d2, d3));

        List<Long> result = promotionService.promoteFromSemifinal(1L, 2);

        assertEquals(2, result.size());
        assertEquals(10L, result.get(0));
        assertEquals(20L, result.get(1));
    }

    @Test
    void promoteFromSemifinal_shouldReturnEmpty_whenNoDuels() {
        when(duelMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());

        List<Long> result = promotionService.promoteFromSemifinal(1L, 8);

        assertTrue(result.isEmpty());
    }
}
