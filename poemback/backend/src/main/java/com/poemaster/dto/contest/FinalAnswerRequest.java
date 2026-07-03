package com.poemaster.dto.contest;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FinalAnswerRequest {

    @NotBlank(message = "答案不能为空")
    private String answer;

    private Integer timeMs;
}
