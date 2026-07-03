package com.poemaster.controller.demo;

import com.poemaster.dto.Result;
import com.poemaster.dto.demo.DemoOverviewResponse;
import com.poemaster.dto.poetry.CreationRankingResponse;
import com.poemaster.dto.poetry.FlowerCommandHistoryResponse;
import com.poemaster.dto.poetry.FlowerCommandRankingResponse;
import com.poemaster.service.demo.DemoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 演示数据控制器。
 * <p>为前端新用户提供隔离的演示数据，避免真实用户数据为空时的界面空状态。
 */
@RestController
@RequestMapping("/api/v1/demo")
@RequiredArgsConstructor
public class DemoController {

    private final DemoService demoService;

    @GetMapping("/overview")
    public Result<DemoOverviewResponse> getOverview() {
        return Result.success(demoService.getOverview());
    }

    @GetMapping("/flower-history")
    public Result<List<FlowerCommandHistoryResponse>> getFlowerHistory() {
        return Result.success(demoService.getFlowerHistory());
    }

    @GetMapping("/flower-ranking")
    public Result<List<FlowerCommandRankingResponse>> getFlowerRanking() {
        return Result.success(demoService.getFlowerRanking());
    }

    @GetMapping("/creation-rankings")
    public Result<List<CreationRankingResponse>> getCreationRankings() {
        return Result.success(demoService.getCreationRankings());
    }
}
