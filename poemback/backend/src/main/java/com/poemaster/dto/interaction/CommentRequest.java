package com.poemaster.dto.interaction;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CommentRequest {

    @NotBlank(message = "评论内容不能为空")
    private String content;

    /** 目标类型：post | poetry_creation，默认 post */
    private String targetType = "post";
}
