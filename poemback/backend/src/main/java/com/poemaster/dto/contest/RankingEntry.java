package com.poemaster.dto.contest;

import lombok.Data;

@Data
public class RankingEntry {

    private Long userId;
    private String nickname;
    private Integer score;
    private Integer correctCount;
    private Integer totalTimeMs;
    private Integer rank;
}
