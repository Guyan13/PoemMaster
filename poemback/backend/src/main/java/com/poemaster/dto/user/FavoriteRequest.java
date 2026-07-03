package com.poemaster.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 添加收藏请求体。
 */
@Data
public class FavoriteRequest {

    @NotBlank(message = "收藏目标类型不能为空")
    private String targetType;

    @NotNull(message = "收藏目标ID不能为空")
    private Long targetId;
}
