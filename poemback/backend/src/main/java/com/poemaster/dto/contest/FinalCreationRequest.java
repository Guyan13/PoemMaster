package com.poemaster.dto.contest;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FinalCreationRequest {

    @NotBlank(message = "主题不能为空")
    private String theme;

    @NotBlank(message = "作品内容不能为空")
    private String content;
}
