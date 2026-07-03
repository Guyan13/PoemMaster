package com.poemaster.dto.poetry;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreationRequest {

    private String title;

    @NotBlank(message = "主题不能为空")
    private String theme;

    @NotBlank(message = "创作内容不能为空")
    private String content;
}
