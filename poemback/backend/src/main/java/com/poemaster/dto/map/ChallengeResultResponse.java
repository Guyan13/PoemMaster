package com.poemaster.dto.map;

import lombok.Data;

@Data
public class ChallengeResultResponse {

    private Long challengeId;
    private Integer totalQuestions;
    private Integer correctCount;
    private Integer score;
    private Integer earnedPoints;
    private String cityName;
    private Boolean cityUnlocked;
}
