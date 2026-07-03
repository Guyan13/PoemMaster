package com.poemaster.controller.level;

import com.poemaster.dto.Result;
import com.poemaster.dto.level.LeaderboardEntryResponse;
import com.poemaster.service.level.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 过级排行榜控制器。
 */
@RestController
@RequestMapping("/api/v1/levels")
@RequiredArgsConstructor
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @GetMapping("/leaderboard")
    public Result<List<LeaderboardEntryResponse>> getLeaderboard(
            @RequestParam(defaultValue = "professional") String levelType,
            @RequestParam(defaultValue = "50") int limit) {
        return Result.success(leaderboardService.getLeaderboard(levelType, limit));
    }
}
