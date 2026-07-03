package com.poemaster.dto.learning;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class LearningRecordResponse {

    private Long id;
    private String module;
    private String title;
    private String description;
    private String icon;
    private LocalDateTime createdAt;
}
