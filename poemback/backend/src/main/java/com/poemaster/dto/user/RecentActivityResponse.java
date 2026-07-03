package com.poemaster.dto.user;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RecentActivityResponse {

    private String activityType;
    private String title;
    private String description;
    private LocalDateTime createdAt;
}
