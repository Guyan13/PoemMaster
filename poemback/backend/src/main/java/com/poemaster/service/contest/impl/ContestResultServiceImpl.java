package com.poemaster.service.contest.impl;

import com.poemaster.dto.contest.RankingEntry;
import com.poemaster.entity.contest.ContestStageLog;
import com.poemaster.entity.user.User;
import com.poemaster.mapper.contest.ContestStageLogMapper;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.contest.ContestResultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 赛事结果归档服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContestResultServiceImpl implements ContestResultService {

    private final ContestStageLogMapper stageLogMapper;
    private final UserMapper userMapper;

    private static final int REWARD_FIRST = 1000;
    private static final int REWARD_SECOND = 600;
    private static final int REWARD_THIRD = 300;
    private static final int REWARD_PARTICIPATION = 50;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void archiveFinalResult(Long contestId, List<RankingEntry> top3) {
        if (top3 == null || top3.isEmpty()) {
            return;
        }

        StringBuilder reason = new StringBuilder("总决赛结果: ");
        for (int i = 0; i < top3.size() && i < 3; i++) {
            RankingEntry entry = top3.get(i);
            reason.append("第").append(i + 1).append("名=")
                    .append(entry.getNickname()).append("(").append(entry.getScore()).append("分) ");
        }

        ContestStageLog logEntry = new ContestStageLog();
        logEntry.setContestId(contestId);
        logEntry.setOldStage("final");
        logEntry.setNewStage("ended");
        logEntry.setTriggeredBy("scheduler");
        logEntry.setReason(reason.toString().trim());
        stageLogMapper.insert(logEntry);

        log.info("赛事结果归档: contestId={}, top3Size={}", contestId, top3.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void distributeRewards(Long contestId, List<RankingEntry> rankings) {
        if (rankings == null || rankings.isEmpty()) {
            return;
        }

        for (int i = 0; i < rankings.size(); i++) {
            RankingEntry entry = rankings.get(i);
            int reward = resolveReward(i);
            addUserPoints(entry.getUserId(), reward);
        }

        log.info("赛事奖励发放完成: contestId={}, totalRankings={}",
                contestId, rankings.size());
    }

    private int resolveReward(int rankIndex) {
        return switch (rankIndex) {
            case 0 -> REWARD_FIRST;
            case 1 -> REWARD_SECOND;
            case 2 -> REWARD_THIRD;
            default -> REWARD_PARTICIPATION;
        };
    }

    private void addUserPoints(Long userId, int points) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return;
        }
        int current = user.getTotalPoints() != null ? user.getTotalPoints() : 0;
        user.setTotalPoints(current + points);
        userMapper.updateById(user);
    }
}
