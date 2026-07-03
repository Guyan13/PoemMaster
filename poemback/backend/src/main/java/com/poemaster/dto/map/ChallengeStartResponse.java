package com.poemaster.dto.map;

import lombok.Data;
import java.util.List;

@Data
public class ChallengeStartResponse {

    private Long challengeId;
    private List<ChallengeQuestion> questions;
    private Integer total;

    @Data
    public static class ChallengeQuestion {
        private Long questionId;
        private String content;
        private List<String> options;
    }
}
