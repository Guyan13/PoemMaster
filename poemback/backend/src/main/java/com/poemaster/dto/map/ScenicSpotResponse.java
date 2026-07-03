package com.poemaster.dto.map;

import lombok.Data;

/**
 * 免票景点响应DTO。
 */
@Data
public class ScenicSpotResponse {

    private Long id;
    private String name;
    private String cityName;
    private String location;
    private String poetryIds;
    private String tasks;
    private String claimedStatus;
}
