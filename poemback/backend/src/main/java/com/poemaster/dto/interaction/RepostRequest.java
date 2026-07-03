package com.poemaster.dto.interaction;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RepostRequest {

    @NotNull(message = "原帖ID不能为空")
    private Long originalPostId;

    @Size(max = 512, message = "转发评论不能超过512字")
    private String comment;
}
