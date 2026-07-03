package com.poemaster.controller.poetry;

import com.poemaster.dto.Result;
import com.poemaster.service.interaction.LikeService;
import com.poemaster.service.poetry.PoetryService;
import com.poemaster.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 诗词库控制器。
 * 处理诗词列表、详情、搜索、每日推荐、按朝代/标签查询、随机获取、点赞等。
 */
@RestController
@RequestMapping("/api/v1/poetry")
@RequiredArgsConstructor
public class PoetryController {

    private final PoetryService poetryService;
    private final LikeService likeService;

    @GetMapping
    public Result<Map<String, Object>> listPoetry(@RequestParam Map<String, Object> params) {
        return Result.success(poetryService.getPoetryList(params));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getPoetryDetail(@PathVariable Long id) {
        return Result.success(poetryService.getPoetryDetail(id));
    }

    @GetMapping("/search")
    public Result<Map<String, Object>> searchPoetry(@RequestParam String keyword) {
        return Result.success(poetryService.searchPoetry(keyword));
    }

    @GetMapping("/daily")
    public Result<Map<String, Object>> getDailyPoetry() {
        return Result.success(poetryService.getDailyPoetry());
    }

    @GetMapping("/recommend")
    public Result<Map<String, Object>> getRecommendedPoetry() {
        return Result.success(poetryService.getRecommendedPoetry());
    }

    @GetMapping("/dynasty/{dynasty}")
    public Result<Map<String, Object>> getPoetryByDynasty(@PathVariable String dynasty) {
        return Result.success(poetryService.getPoetryByDynasty(dynasty));
    }

    @GetMapping("/tag/{tag}")
    public Result<Map<String, Object>> getPoetryByTag(@PathVariable String tag) {
        return Result.success(poetryService.getPoetryByTag(tag));
    }

    @GetMapping("/random")
    public Result<Map<String, Object>> getRandomPoetry() {
        return Result.success(poetryService.getRandomPoetry());
    }

    @PostMapping("/{id}/like")
    public Result<Void> likePoetry(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        likeService.like(userId, "poetry", id);
        return Result.success(null);
    }

    @DeleteMapping("/{id}/like")
    public Result<Void> unlikePoetry(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        likeService.unlike(userId, "poetry", id);
        return Result.success(null);
    }
}
