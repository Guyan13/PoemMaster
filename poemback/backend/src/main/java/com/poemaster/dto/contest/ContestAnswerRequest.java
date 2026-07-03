package com.poemaster.dto.contest;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ContestAnswerRequest {

    @NotBlank(message = "答案不能为空")
    private String answer;

    @JsonProperty("answerTimeMs")
    private Integer answerTimeMs;

    @JsonProperty("timeUsedMs")
    private void setTimeUsedMs(Integer timeUsedMs) {
        this.answerTimeMs = timeUsedMs;
    }
}
