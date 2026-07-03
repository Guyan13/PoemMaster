package com.poemaster.scheduler;

import com.poemaster.dto.level.LeaderboardEntryResponse;
import com.poemaster.service.level.LeaderboardArchiveService;
import com.poemaster.service.level.LeaderboardService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RankingSchedulerTest {

    @Mock
    private LeaderboardService leaderboardService;

    @Mock
    private LeaderboardArchiveService archiveService;

    @InjectMocks
    private RankingScheduler scheduler;

    @Test
    void archiveDailyLeaderboard_shouldArchiveBothLevelTypes() {
        LeaderboardEntryResponse e1 = new LeaderboardEntryResponse();
        e1.setUserId(1L);

        when(leaderboardService.getLeaderboard(anyString(), anyInt()))
                .thenReturn(Arrays.asList(e1));

        scheduler.archiveDailyLeaderboard();

        verify(archiveService, times(2)).archiveLeaderboard(anyString(), eq("daily"), any());
    }

    @Test
    void archiveWeeklyLeaderboard_shouldArchiveBothLevelTypes() {
        LeaderboardEntryResponse e1 = new LeaderboardEntryResponse();
        e1.setUserId(1L);

        when(leaderboardService.getLeaderboard(anyString(), anyInt()))
                .thenReturn(Arrays.asList(e1));

        scheduler.archiveWeeklyLeaderboard();

        verify(archiveService, times(2)).archiveLeaderboard(anyString(), eq("weekly"), any());
    }

    @Test
    void archiveSeasonLeaderboard_shouldArchiveBothLevelTypes() {
        LeaderboardEntryResponse e1 = new LeaderboardEntryResponse();
        e1.setUserId(1L);

        when(leaderboardService.getLeaderboard(anyString(), anyInt()))
                .thenReturn(Arrays.asList(e1));

        scheduler.archiveSeasonLeaderboard();

        verify(archiveService, times(2)).archiveLeaderboard(anyString(), eq("season"), any());
    }
}
