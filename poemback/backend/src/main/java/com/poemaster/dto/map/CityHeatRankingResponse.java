package com.poemaster.dto.map;

import lombok.Data;

@Data
public class CityHeatRankingResponse {

    private Long cityId;
    private String cityName;
    private Integer occupationCount;
}
