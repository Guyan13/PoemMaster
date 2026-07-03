package com.poemaster.dto.report;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReportResponse {

    private Long id;
    private Long reporterId;
    private String targetType;
    private Long targetId;
    private String reasonType;
    private String description;
    private String status;
    private Long handlerId;
    private String result;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;
}
