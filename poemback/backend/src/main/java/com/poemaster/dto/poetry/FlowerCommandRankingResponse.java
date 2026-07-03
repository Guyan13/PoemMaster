package com.poemaster.dto.poetry;

import lombok.Data;

@Data
public class FlowerCommandRankingResponse {
    private Long userId;
    private String nickname;
    private Integer totalScore;
    private Integer rank;
}
