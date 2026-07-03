package com.poemaster.controller.admin;

import com.poemaster.dto.Result;
import com.poemaster.dto.contest.ContestStageTransitionRequest;
import com.poemaster.service.contest.ContestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 运营后台 — 赛事管理控制器。
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/contests")
@RequiredArgsConstructor
public class AdminContestController {

    private final ContestService contestService;

    /**
     * 手动触发赛事阶段推进。
     *
     * <p>注：当前为预留端点，实际推进逻辑由 {@code ContestScheduler} 自动执行。
     * 如需支持手动强制推进，可在此调用 ContestScheduler 的推进方法。
     */
    @PostMapping("/{contestId}/transition")
    public Result<Void> transitionStage(
            @PathVariable Long contestId,
            @Valid @RequestBody ContestStageTransitionRequest request) {
        log.info("手动触发赛事阶段推进: contestId={}, targetStage={}",
                contestId, request.getTargetStage());
        contestService.updateStage(contestId, null, request.getTargetStage());
        return Result.success(null);
    }
}
