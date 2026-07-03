package com.poemaster.dto.map;

import lombok.Data;

@Data
public class ChallengeSubmitRequest {

    private Long challengeId;
    private Long questionId;
    private String answer;
}
