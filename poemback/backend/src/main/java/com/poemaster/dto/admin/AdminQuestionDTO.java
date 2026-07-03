package com.poemaster.dto.admin;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AdminQuestionDTO {

    private Long id;
    private Integer level;
    private String levelType;
    private String questionType;
    private String category;
    private String content;
    private String options;
    private String answer;
    private Integer score;
    private String source;
    private Integer difficulty;
    private String explanation;
    private Integer status;
    private LocalDateTime createdAt;
}
