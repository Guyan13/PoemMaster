package com.poemaster.controller.level;

import com.poemaster.dto.Result;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.level.ReviewListResponse;
import com.poemaster.service.level.ReviewListService;
import com.poemaster.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 复习清单控制器。
 */
@RestController
@RequestMapping("/api/v1/levels")
@RequiredArgsConstructor
public class ReviewListController {

    private final ReviewListService reviewListService;

    @GetMapping("/review")
    public Result<PageResult<ReviewListResponse>> listReviews(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(reviewListService.listReviews(userId, page, size));
    }

    @PostMapping("/review/add")
    public Result<Void> addReview(@RequestBody Map<String, Object> body) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        Long questionId = Long.valueOf(String.valueOf(body.get("questionId")));
        String note = body.containsKey("note") ? String.valueOf(body.get("note")) : null;
        reviewListService.addReview(userId, questionId, note);
        return Result.success(null);
    }

    @PostMapping("/review/remove")
    public Result<Void> removeReview(@RequestBody Map<String, Object> body) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        Long questionId = Long.valueOf(String.valueOf(body.get("questionId")));
        reviewListService.removeReviewByQuestionId(userId, questionId);
        return Result.success(null);
    }
}
