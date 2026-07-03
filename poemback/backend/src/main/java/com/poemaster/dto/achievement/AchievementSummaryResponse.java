package com.poemaster.dto.achievement;

import lombok.Data;

/**
 * 成就徽章汇总统计响应体。
 */
@Data
public class AchievementSummaryResponse {

    private Integer total;
    private Integer obtained;
    private Integer totalPoints;
    private AchievementResponse latest;
}
