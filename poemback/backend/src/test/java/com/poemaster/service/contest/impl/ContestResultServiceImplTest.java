package com.poemaster.service.contest.impl;

import com.poemaster.dto.contest.RankingEntry;
import com.poemaster.entity.user.User;
import com.poemaster.mapper.contest.ContestStageLogMapper;
import com.poemaster.mapper.user.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContestResultServiceImplTest {

    @Mock
    private ContestStageLogMapper stageLogMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private ContestResultServiceImpl resultService;

    @Test
    void archiveFinalResult_shouldInsertLog_whenTop3Present() {
        RankingEntry e1 = new RankingEntry();
        e1.setNickname("Alice");
        e1.setScore(100);

        resultService.archiveFinalResult(1L, Arrays.asList(e1));

        ArgumentCaptor<com.poemaster.entity.contest.ContestStageLog> captor =
                ArgumentCaptor.forClass(com.poemaster.entity.contest.ContestStageLog.class);
        verify(stageLogMapper).insert(captor.capture());

        assertEquals("final", captor.getValue().getOldStage());
        assertEquals("ended", captor.getValue().getNewStage());
        assertTrue(captor.getValue().getReason().contains("Alice"));
    }

    @Test
    void archiveFinalResult_shouldDoNothing_whenTop3Empty() {
        resultService.archiveFinalResult(1L, Collections.emptyList());

        verify(stageLogMapper, never()).insert(any());
    }

    @Test
    void distributeRewards_shouldAddPointsToUsers() {
        RankingEntry e1 = new RankingEntry();
        e1.setUserId(1L);
        e1.setScore(100);
        RankingEntry e2 = new RankingEntry();
        e2.setUserId(2L);
        e2.setScore(80);

        User u1 = new User();
        u1.setId(1L);
        u1.setTotalPoints(50);
        User u2 = new User();
        u2.setId(2L);
        u2.setTotalPoints(30);

        when(userMapper.selectById(1L)).thenReturn(u1);
        when(userMapper.selectById(2L)).thenReturn(u2);

        resultService.distributeRewards(1L, Arrays.asList(e1, e2));

        assertEquals(1050, u1.getTotalPoints());
        assertEquals(630, u2.getTotalPoints());
        verify(userMapper, times(2)).updateById(any(User.class));
    }

    @Test
    void distributeRewards_shouldSkip_whenUserNotFound() {
        RankingEntry e1 = new RankingEntry();
        e1.setUserId(99L);

        when(userMapper.selectById(99L)).thenReturn(null);

        resultService.distributeRewards(1L, Arrays.asList(e1));

        verify(userMapper, never()).updateById(any());
    }
}
