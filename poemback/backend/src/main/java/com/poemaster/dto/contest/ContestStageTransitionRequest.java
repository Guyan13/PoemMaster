package com.poemaster.dto.contest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 手动触发赛事阶段推进请求（Admin用）。
 */
@Data
public class ContestStageTransitionRequest {

    @NotNull
    private Long contestId;

    @NotBlank
    private String targetStage;

    private String reason;
}
