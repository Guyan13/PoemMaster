package com.poemaster.dto.poetry;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GuessPoemAnswerRequest {

    @NotBlank(message = "答案不能为空")
    private String answer;
}
