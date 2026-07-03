package com.poemaster.dto.poetry;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class AiCreationGenerateRequest {

    @NotBlank(message = "主题不能为空")
    private String theme;
    private String title;
    private String draft;
    private String mode;
    private String templateName;
    private String genre;
    private Integer lines;
    private Integer wordsPerLine;
    private Integer words;
    private List<String> pattern;
}
