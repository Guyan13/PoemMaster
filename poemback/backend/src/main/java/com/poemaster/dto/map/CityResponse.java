package com.poemaster.dto.map;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CityResponse {

    private Long id;
    private String cityName;
    private String cityCode;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Long poetryId;
    private String description;
    private Integer unlockRadiusMeters;
    private Boolean isUnlocked;
}
