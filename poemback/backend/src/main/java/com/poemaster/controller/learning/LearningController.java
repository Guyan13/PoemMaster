package com.poemaster.controller.learning;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poemaster.dto.Result;
import com.poemaster.dto.learning.LearningPlanResponse;
import com.poemaster.dto.learning.LearningRecordResponse;
import com.poemaster.dto.learning.LearningStatsResponse;
import com.poemaster.service.learning.LearningService;
import com.poemaster.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/users/me")
@RequiredArgsConstructor
public class LearningController {

    private final LearningService learningService;

    @GetMapping("/plans")
    public Result<List<LearningPlanResponse>> listPlans() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(learningService.listPlans(userId));
    }

    @PostMapping("/plans")
    public Result<LearningPlanResponse> createPlan(@RequestBody Map<String, Object> body) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        String title = String.valueOf(body.getOrDefault("title", ""));
        String freq = String.valueOf(body.getOrDefault("freq", "daily"));
        return Result.success(learningService.createPlan(userId, title, freq));
    }

    @PutMapping("/plans/{planId}")
    public Result<Void> updatePlan(@PathVariable Long planId,
                                    @RequestBody Map<String, Object> body) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        String title = body.containsKey("title") ? String.valueOf(body.get("title")) : null;
        String freq = body.containsKey("freq") ? String.valueOf(body.get("freq")) : null;
        Boolean enabled = body.containsKey("enabled") ? Boolean.valueOf(String.valueOf(body.get("enabled"))) : null;
        learningService.updatePlan(userId, planId, title, freq, enabled);
        return Result.success(null);
    }

    @DeleteMapping("/plans/{planId}")
    public Result<Void> deletePlan(@PathVariable Long planId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        learningService.deletePlan(userId, planId);
        return Result.success(null);
    }

    @GetMapping("/records")
    public Result<IPage<LearningRecordResponse>> listRecords(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(learningService.listRecords(userId, page, size));
    }

    @GetMapping("/records/stats")
    public Result<LearningStatsResponse> getStats() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(learningService.getStats(userId));
    }
}
