package com.poemaster.scheduler;

import com.poemaster.entity.contest.Contest;
import com.poemaster.service.contest.ContestPromotionService;
import com.poemaster.service.contest.ContestResultService;
import com.poemaster.service.contest.ContestService;
import com.poemaster.service.notification.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContestSchedulerTest {

    @Mock
    private ContestPromotionService promotionService;

    @Mock
    private ContestResultService resultService;

    @Mock
    private ContestService contestService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private ContestScheduler scheduler;

    @Test
    void scanContestStages_shouldTransitionRegistrationToPreliminary() {
        Contest contest = new Contest();
        contest.setId(1L);
        contest.setStage("registration");
        contest.setRegistrationEnd(LocalDateTime.now().minusMinutes(1));

        when(contestService.findActiveContests())
                .thenReturn(Arrays.asList(contest));
        when(contestService.updateStage(1L, "registration", "preliminary"))
                .thenReturn(true);

        scheduler.scanContestStages();

        verify(contestService).updateStage(1L, "registration", "preliminary");
        verify(contestService).saveStageLog(any());
    }

    @Test
    void scanContestStages_shouldTransitionPreliminaryToSemifinal() {
        Contest contest = new Contest();
        contest.setId(1L);
        contest.setStage("preliminary");
        contest.setSemifinalStart(LocalDateTime.now().minusMinutes(1));

        when(contestService.findActiveContests())
                .thenReturn(Arrays.asList(contest));
        when(contestService.updateStage(1L, "preliminary", "semifinal"))
                .thenReturn(true);
        when(promotionService.promoteFromPreliminary(1L, 32))
                .thenReturn(Arrays.asList(10L));

        scheduler.scanContestStages();

        verify(promotionService).promoteFromPreliminary(1L, 32);
        verify(contestService).updateStage(1L, "preliminary", "semifinal");
    }

    @Test
    void scanContestStages_shouldSkip_whenNoContests() {
        when(contestService.findActiveContests())
                .thenReturn(Collections.emptyList());

        scheduler.scanContestStages();

        verify(contestService, never()).updateStage(any(), any(), any());
    }
}
