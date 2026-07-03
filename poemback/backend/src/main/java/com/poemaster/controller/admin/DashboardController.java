package com.poemaster.controller.admin;

import com.poemaster.dto.Result;
import com.poemaster.dto.admin.DashboardStats;
import com.poemaster.dto.admin.TrendData;
import com.poemaster.service.admin.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/overview")
    public Result<DashboardStats> getOverview() {
        return Result.success(dashboardService.getOverview());
    }

    @GetMapping("/trend/users")
    public Result<List<TrendData>> getUserTrend(
            @RequestParam(defaultValue = "7") int days) {
        return Result.success(dashboardService.getUserGrowthTrend(days));
    }

    @GetMapping("/trend/posts")
    public Result<List<TrendData>> getPostTrend(
            @RequestParam(defaultValue = "7") int days) {
        return Result.success(dashboardService.getPostTrend(days));
    }

    @GetMapping("/trend/contests")
    public Result<List<TrendData>> getContestTrend(
            @RequestParam(defaultValue = "7") int days) {
        return Result.success(dashboardService.getContestTrend(days));
    }
}
