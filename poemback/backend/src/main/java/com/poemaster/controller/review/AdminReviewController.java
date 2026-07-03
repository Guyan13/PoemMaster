package com.poemaster.controller.review;

import com.poemaster.dto.Result;
import com.poemaster.dto.review.ReviewActionRequest;
import com.poemaster.enums.ContentType;
import com.poemaster.service.review.ContentReviewAdminService;
import com.poemaster.service.review.ContentReviewService;
import com.poemaster.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 管理端内容审核Controller。
 */
@RestController
@RequestMapping("/api/v1/admin/review")
@RequiredArgsConstructor
public class AdminReviewController {

    private final ContentReviewService contentReviewService;
    private final ContentReviewAdminService contentReviewAdminService;

    @GetMapping("/pending/machine")
    public Result<List<Map<String, Object>>> listPendingMachineReviews(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        ContentType contentType = parseContentType(type);
        return Result.success(contentReviewAdminService.listPendingMachineReviews(contentType, page, size));
    }

    @GetMapping("/pending/manual")
    public Result<List<Map<String, Object>>> listPendingManualReviews(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        ContentType contentType = parseContentType(type);
        return Result.success(contentReviewAdminService.listPendingManualReviews(contentType, page, size));
    }

    @PostMapping("/{type}/{id}/machine-approve")
    public Result<Void> machineApprove(@PathVariable String type, @PathVariable Long id) {
        contentReviewService.machineApprove(contentReviewService.parseContentType(type), id);
        return Result.success(null);
    }

    @PostMapping("/{type}/{id}/machine-reject")
    public Result<Void> machineReject(@PathVariable String type, @PathVariable Long id,
                                      @Valid @RequestBody ReviewActionRequest request) {
        contentReviewService.machineReject(contentReviewService.parseContentType(type), id, request.getRemark());
        return Result.success(null);
    }

    @PostMapping("/{type}/{id}/manual-approve")
    public Result<Void> manualApprove(@PathVariable String type, @PathVariable Long id,
                                      @Valid @RequestBody ReviewActionRequest request) {
        Long reviewerId = SecurityUtil.getCurrentUserIdOrThrow();
        contentReviewService.manualApprove(contentReviewService.parseContentType(type), id, reviewerId, request.getRemark());
        return Result.success(null);
    }

    @PostMapping("/{type}/{id}/manual-reject")
    public Result<Void> manualReject(@PathVariable String type, @PathVariable Long id,
                                     @Valid @RequestBody ReviewActionRequest request) {
        Long reviewerId = SecurityUtil.getCurrentUserIdOrThrow();
        contentReviewService.manualReject(contentReviewService.parseContentType(type), id, reviewerId, request.getRemark());
        return Result.success(null);
    }

    private ContentType parseContentType(String type) {
        if (type == null || type.isBlank()) {
            return null;
        }
        return contentReviewService.parseContentType(type);
    }
}
