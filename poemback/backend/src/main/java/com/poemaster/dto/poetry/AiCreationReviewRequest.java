package com.poemaster.dto.poetry;

import lombok.Data;

import java.util.List;

@Data
public class AiCreationReviewRequest {

    private String theme;
    private String title;
    private String content;
    private String poem;
    private String mode;
    private String templateName;
    private String genre;
    private Integer lines;
    private Integer wordsPerLine;
    private Integer words;
    private List<String> pattern;
}
