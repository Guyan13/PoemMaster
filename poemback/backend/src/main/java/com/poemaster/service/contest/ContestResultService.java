package com.poemaster.service.contest;

import com.poemaster.dto.contest.RankingEntry;

import java.util.List;

/**
 * 赛事结果归档服务。
 */
public interface ContestResultService {

    /**
     * 归档赛事最终结果（冠亚季军）。
     *
     * @param contestId 赛事ID
     * @param top3      前三名排名
     */
    void archiveFinalResult(Long contestId, List<RankingEntry> top3);

    /**
     * 发放赛事奖励积分。
     *
     * @param contestId 赛事ID
     * @param rankings  完整排名
     */
    void distributeRewards(Long contestId, List<RankingEntry> rankings);
}
