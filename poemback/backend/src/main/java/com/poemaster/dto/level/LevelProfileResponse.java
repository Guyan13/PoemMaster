package com.poemaster.dto.level;

import lombok.Data;

@Data
public class LevelProfileResponse {

    /** professional 版本当前等级 */
    private Integer professionalLevel;

    /** international 版本当前等级 */
    private Integer internationalLevel;

    /** 最近活跃版本等级（兼容） */
    private Integer currentLevel;

    /** 最近活跃版本类型（兼容） */
    private String levelType;

    private Integer totalPoints;
    private Integer nextLevelProgress;
    private Integer totalExams;
    private Integer passedExams;
}
