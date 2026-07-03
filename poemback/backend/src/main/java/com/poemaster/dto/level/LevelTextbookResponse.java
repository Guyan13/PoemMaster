package com.poemaster.dto.level;

import lombok.Data;

@Data
public class LevelTextbookResponse {

    private Long id;
    private String textbookCode;
    private String moduleId;
    private String name;
    private String status;
    private String description;
    private Integer startLevel;
    private Integer totalLevels;
    private Integer questionCount;
    private Integer sortOrder;
    private Integer enabled;
}
