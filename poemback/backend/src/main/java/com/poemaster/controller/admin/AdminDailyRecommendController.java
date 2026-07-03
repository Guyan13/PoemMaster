package com.poemaster.controller.admin;

import com.poemaster.dto.Result;
import com.poemaster.dto.admin.AdminDailyRecommendDTO;
import com.poemaster.dto.common.PageResult;
import com.poemaster.service.admin.AdminDailyRecommendService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 管理后台 — 每日推荐控制器。
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/recommends")
@RequiredArgsConstructor
public class AdminDailyRecommendController {

    private final AdminDailyRecommendService adminDailyRecommendService;

    @GetMapping
    public Result<PageResult<AdminDailyRecommendDTO>> listRecommends(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String recommendType) {
        if (size > 100) {
            size = 100;
        }
        return Result.success(adminDailyRecommendService.listRecommends(page, size, recommendType));
    }

    @GetMapping("/{id}")
    public Result<AdminDailyRecommendDTO> getRecommendDetail(@PathVariable Long id) {
        return Result.success(adminDailyRecommendService.getRecommendDetail(id));
    }

    @PostMapping
    public Result<Void> createRecommend(@RequestBody AdminDailyRecommendDTO dto) {
        adminDailyRecommendService.createRecommend(dto);
        return Result.success(null);
    }

    @PutMapping("/{id}")
    public Result<Void> updateRecommend(@PathVariable Long id, @RequestBody AdminDailyRecommendDTO dto) {
        adminDailyRecommendService.updateRecommend(id, dto);
        return Result.success(null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteRecommend(@PathVariable Long id) {
        adminDailyRecommendService.deleteRecommend(id);
        return Result.success(null);
    }
}
