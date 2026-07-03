package com.poemaster.service.contest;

import java.util.List;

/**
 * 赛事晋级名单计算服务。
 */
public interface ContestPromotionService {

    /**
     * 海选结束，按排名取前 N 名晋级半决赛。
     *
     * @param contestId 赛事ID
     * @param topN      晋级人数
     * @return 晋级用户ID列表
     */
    List<Long> promoteFromPreliminary(Long contestId, int topN);

    /**
     * 半决赛结束，按飞花令对抗结果取胜者晋级总决赛。
     *
     * @param contestId 赛事ID
     * @param topN      晋级人数
     * @return 晋级用户ID列表
     */
    List<Long> promoteFromSemifinal(Long contestId, int topN);
}
