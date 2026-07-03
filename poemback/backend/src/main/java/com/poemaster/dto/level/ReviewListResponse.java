package com.poemaster.dto.level;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReviewListResponse {

    private Long id;
    private Long userId;
    private Long questionId;
    private String reviewType;
    private String note;
    private String status;
    private String progress;
    private LocalDateTime createdAt;
}
