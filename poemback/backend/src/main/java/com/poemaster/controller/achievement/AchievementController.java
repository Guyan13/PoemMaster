package com.poemaster.controller.achievement;

import com.poemaster.dto.Result;
import com.poemaster.dto.achievement.AchievementResponse;
import com.poemaster.dto.achievement.AchievementSummaryResponse;
import com.poemaster.service.achievement.AchievementService;
import com.poemaster.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 成就徽章控制器。
 */
@RestController
@RequestMapping("/api/v1/users/me")
@RequiredArgsConstructor
public class AchievementController {

    private final AchievementService achievementService;

    @GetMapping("/achievements")
    public Result<List<AchievementResponse>> listAchievements() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(achievementService.listUserAchievements(userId));
    }

    @GetMapping("/achievements/summary")
    public Result<AchievementSummaryResponse> getSummary() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(achievementService.getSummary(userId));
    }
}
