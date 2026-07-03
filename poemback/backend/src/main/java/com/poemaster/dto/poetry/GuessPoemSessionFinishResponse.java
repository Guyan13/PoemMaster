package com.poemaster.dto.poetry;

import lombok.Data;

@Data
public class GuessPoemSessionFinishResponse {

    private Integer totalQuestions;
    private Integer correctCount;
    private Integer score;
    private Integer earnedPoints;
}
