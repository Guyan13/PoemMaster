package com.poemaster.dto.review;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 审核动作请求。
 */
@Data
public class ReviewActionRequest {

    private String remark;

    @NotBlank(message = "目标类型不能为空")
    private String targetType;

    @NotBlank(message = "目标ID不能为空")
    private String targetId;
}
