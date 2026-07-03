package com.poemaster.dto.contest;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DuelAnswerRequest {

    @NotBlank(message = "诗句不能为空")
    private String answer;

    private Integer timeMs;
}
