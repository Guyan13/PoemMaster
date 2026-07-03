package com.poemaster.service.level.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.level.LeaderboardEntryResponse;
import com.poemaster.dto.level.LeaderboardHistoryResponse;
import com.poemaster.entity.level.LeaderboardHistory;
import com.poemaster.mapper.level.LeaderboardHistoryMapper;
import com.poemaster.service.level.LeaderboardArchiveService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * 排行榜归档服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LeaderboardArchiveServiceImpl implements LeaderboardArchiveService {

    private final LeaderboardHistoryMapper historyMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void archiveLeaderboard(String boardType, String periodType,
                                   List<LeaderboardEntryResponse> entries) {
        if (entries == null || entries.isEmpty()) {
            return;
        }

        LocalDate today = LocalDate.now();
        LocalDate periodEnd = today;
        LocalDate periodStart = resolvePeriodStart(periodType, today);

        for (LeaderboardEntryResponse entry : entries) {
            LeaderboardHistory history = new LeaderboardHistory();
            history.setBoardType(boardType);
            history.setPeriodType(periodType);
            history.setPeriodStart(periodStart);
            history.setPeriodEnd(periodEnd);
            history.setUserId(entry.getUserId());
            history.setNickname(entry.getNickname());
            history.setAvatarUrl(entry.getAvatarUrl());
            history.setLevelType(null);
            history.setLevelValue(entry.getLevel());
            history.setRankNumber(entry.getRank());
            history.setScore(null);
            historyMapper.insert(history);
        }

        log.info("排行榜归档完成: boardType={}, periodType={}, entries={}",
                boardType, periodType, entries.size());
    }

    @Override
    public List<LeaderboardHistoryResponse> getHistory(String boardType,
                                                        String periodType,
                                                        LocalDate periodDate) {
        LambdaQueryWrapper<LeaderboardHistory> wrapper =
                new LambdaQueryWrapper<LeaderboardHistory>()
                        .eq(LeaderboardHistory::getBoardType, boardType)
                        .eq(LeaderboardHistory::getPeriodType, periodType)
                        .le(LeaderboardHistory::getPeriodStart, periodDate)
                        .ge(LeaderboardHistory::getPeriodEnd, periodDate)
                        .orderByAsc(LeaderboardHistory::getRankNumber);

        return historyMapper.selectList(wrapper).stream()
                .map(this::convert)
                .toList();
    }

    private LocalDate resolvePeriodStart(String periodType, LocalDate today) {
        return switch (periodType) {
            case "daily" -> today;
            case "weekly" -> today.minusDays(6);
            case "season" -> today.minusDays(89);
            default -> today;
        };
    }

    private LeaderboardHistoryResponse convert(LeaderboardHistory history) {
        LeaderboardHistoryResponse response = new LeaderboardHistoryResponse();
        BeanUtils.copyProperties(history, response);
        return response;
    }
}
