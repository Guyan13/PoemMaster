package com.poemaster.dto.map;

import lombok.Data;

@Data
public class ChallengeSubmitResponse {

    private Boolean correct;
    private Integer currentScore;
    private Integer remaining;
}
