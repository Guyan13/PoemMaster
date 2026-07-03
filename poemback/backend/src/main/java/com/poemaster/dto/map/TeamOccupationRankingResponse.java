package com.poemaster.dto.map;

import lombok.Data;

@Data
public class TeamOccupationRankingResponse {

    private Long teamId;
    private String teamName;
    private Integer occupiedCityCount;
    private Integer totalPoints;
}
