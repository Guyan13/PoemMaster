package com.poemaster.dto.recommend;

import lombok.Data;
import java.time.LocalDate;

/**
 * 每日推荐响应DTO。
 */
@Data
public class DailyRecommendResponse {

    private Long id;
    private Long poetryId;
    private String recommendType;
    private LocalDate recommendDate;
    private String title;
    private String description;
    private String coverUrl;
    private Integer sortOrder;
}
