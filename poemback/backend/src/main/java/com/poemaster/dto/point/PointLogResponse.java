package com.poemaster.dto.point;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PointLogResponse {

    private Long id;
    private Integer points;
    private String sourceType;
    private Long sourceId;
    private String description;
    private LocalDateTime createdAt;
}
