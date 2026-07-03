package com.poemaster.dto.poetry;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FlowerCommandSubmitRequest {

    @NotBlank(message = "关键字不能为空")
    private String keyword;

    @NotBlank(message = "诗句不能为空")
    private String inputPoetry;
}
