package com.poemaster.dto.map;

import lombok.Data;

@Data
public class RankingResponse {

    private Long userId;
    private String nickname;
    private Integer occupiedCount;
    private Integer totalPoints;
}
