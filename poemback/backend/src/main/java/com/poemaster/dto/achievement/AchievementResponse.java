package com.poemaster.dto.achievement;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 成就徽章响应体。
 */
@Data
public class AchievementResponse {

    private Long id;
    private String code;
    private String name;
    private String description;
    private String category;
    private String iconUrl;
    private String conditionDesc;
    private Integer points;
    private Boolean obtained;
    private LocalDateTime grantedAt;
}
