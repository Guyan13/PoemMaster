package com.poemaster.dto.learning;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class LearningPlanResponse {

    private Long id;
    private String title;
    private String freq;
    private LocalTime remindTime;
    private Integer done;
    private Integer total;
    private Boolean enabled;
    private LocalDateTime createdAt;
}
