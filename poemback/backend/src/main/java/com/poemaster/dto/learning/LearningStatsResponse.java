package com.poemaster.dto.learning;

import lombok.Data;
import java.util.Map;

/**
 * 学习记录统计响应体。
 */
@Data
public class LearningStatsResponse {

    private Integer totalDays;
    private Integer currentStreak;
    private Integer totalRecords;
    private Map<String, Integer> moduleCounts;
}
