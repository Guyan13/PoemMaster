package com.poemaster.dto.contest;

import lombok.Data;

@Data
public class PracticeResultResponse {

    private Long practiceId;
    private Integer totalQuestions;
    private Integer correctCount;
    private Integer score;
    private Integer earnedPoints;
}
