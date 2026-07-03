package com.poemaster.dto.review;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户内容重提请求。
 */
@Data
public class ResubmitRequest {

    @NotBlank(message = "目标类型不能为空")
    private String targetType;

    @NotBlank(message = "目标ID不能为空")
    private String targetId;

    @NotBlank(message = "新内容不能为空")
    private String newContent;
}
