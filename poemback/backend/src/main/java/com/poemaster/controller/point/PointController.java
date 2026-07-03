package com.poemaster.controller.point;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poemaster.dto.Result;
import com.poemaster.dto.point.PointLogResponse;
import com.poemaster.dto.point.PointTaskResponse;
import com.poemaster.service.point.PointService;
import com.poemaster.service.point.PointTaskService;
import com.poemaster.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/points")
@RequiredArgsConstructor
public class PointController {

    private final PointService pointService;
    private final PointTaskService pointTaskService;

    @GetMapping("/balance")
    public Result<Integer> getBalance() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(pointService.getBalance(userId));
    }

    @GetMapping("/logs")
    public Result<IPage<PointLogResponse>> getLogs(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(pointService.getLogs(userId, page, size));
    }

    @GetMapping("/tasks")
    public Result<List<PointTaskResponse>> listTasks() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(pointTaskService.listTasks(userId));
    }

    @PostMapping("/tasks/{taskId}/claim")
    public Result<Void> claimTask(@PathVariable Long taskId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        pointTaskService.claimTask(userId, taskId);
        return Result.success(null);
    }

    @PostMapping("/sync")
    public Result<Integer> syncPoints(@RequestParam int points) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        pointService.addPoints(userId, points, "sync", null, "积分同步");
        return Result.success(pointService.getBalance(userId));
    }
}
