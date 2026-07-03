package com.poemaster.dto.point;

import lombok.Data;

@Data
public class PointTaskResponse {

    private Long id;
    private String name;
    private String description;
    private String taskType;
    private Integer points;
    private Integer requiredCount;
    private String icon;
    private Boolean claimed;
}
