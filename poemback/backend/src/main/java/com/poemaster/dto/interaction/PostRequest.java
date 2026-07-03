package com.poemaster.dto.interaction;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PostRequest {

    @NotBlank(message = "帖子类型不能为空")
    private String postType;

    private String title;

    @NotBlank(message = "内容不能为空")
    private String content;

    private String tags;
    private String mediaUrls;
}
