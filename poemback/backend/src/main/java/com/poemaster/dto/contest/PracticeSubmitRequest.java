package com.poemaster.dto.contest;

import lombok.Data;

@Data
public class PracticeSubmitRequest {

    private Long practiceId;
    private Long questionId;
    private String answer;
}
