package com.poemaster.dto.poetry;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CreationResponse {

    private Long id;
    private String title;
    private String theme;
    private String content;
    private Integer aiScore;
    private String aiComment;
    private Boolean isPublished;
    private LocalDateTime createdAt;
}
