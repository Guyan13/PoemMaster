package com.poemaster.service.level.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.level.LeaderboardEntryResponse;
import com.poemaster.dto.level.LeaderboardHistoryResponse;
import com.poemaster.entity.level.LeaderboardHistory;
import com.poemaster.mapper.level.LeaderboardHistoryMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaderboardArchiveServiceImplTest {

    @Mock
    private LeaderboardHistoryMapper historyMapper;

    @InjectMocks
    private LeaderboardArchiveServiceImpl archiveService;

    @Test
    void archiveLeaderboard_shouldInsertHistoryEntries() {
        LeaderboardEntryResponse e1 = new LeaderboardEntryResponse();
        e1.setUserId(1L);
        e1.setNickname("Alice");
        e1.setRank(1);
        e1.setLevel(5);

        archiveService.archiveLeaderboard("level:professional", "daily",
                Arrays.asList(e1));

        ArgumentCaptor<LeaderboardHistory> captor =
                ArgumentCaptor.forClass(LeaderboardHistory.class);
        verify(historyMapper).insert(captor.capture());

        assertEquals("level:professional", captor.getValue().getBoardType());
        assertEquals("daily", captor.getValue().getPeriodType());
        assertEquals(1, captor.getValue().getRankNumber());
    }

    @Test
    void archiveLeaderboard_shouldDoNothing_whenEntriesEmpty() {
        archiveService.archiveLeaderboard("level", "daily", Collections.emptyList());

        verify(historyMapper, never()).insert(any());
    }

    @Test
    void getHistory_shouldReturnMappedList() {
        LeaderboardHistory h1 = new LeaderboardHistory();
        h1.setId(1L);
        h1.setBoardType("level:professional");
        h1.setPeriodType("daily");
        h1.setRankNumber(1);

        when(historyMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(h1));

        List<LeaderboardHistoryResponse> result = archiveService.getHistory(
                "level:professional", "daily", LocalDate.now());

        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getRankNumber());
    }
}
