package com.poemaster.dto.poetry;

import lombok.Data;

@Data
public class FlowerCommandResponse {

    private Boolean isValid;
    private MatchedPoetry matchedPoetry;
    private Integer score;
    private Double timeUsedSeconds;

    @Data
    public static class MatchedPoetry {
        private Long id;
        private String title;
        private String author;
        private String content;
    }
}
