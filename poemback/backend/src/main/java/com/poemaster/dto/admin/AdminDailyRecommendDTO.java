package com.poemaster.dto.admin;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class AdminDailyRecommendDTO {

    private Long id;
    private Long poetryId;
    private String recommendType;
    private LocalDate recommendDate;
    private String title;
    private String description;
    private String coverUrl;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime createdAt;
}
