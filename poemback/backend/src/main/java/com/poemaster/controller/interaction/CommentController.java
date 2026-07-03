package com.poemaster.controller.interaction;

import com.poemaster.dto.Result;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.interaction.CommentRequest;
import com.poemaster.dto.interaction.CommentResponse;
import com.poemaster.dto.report.ReportRequest;
import com.poemaster.service.interaction.CommentService;
import com.poemaster.service.report.ReportService;
import com.poemaster.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/interactions/posts")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;
    private final ReportService reportService;

    @GetMapping("/{postId}/comments")
    public Result<PageResult<CommentResponse>> listComments(
            @PathVariable Long postId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(commentService.listComments(postId, page, size));
    }

    @PostMapping("/{postId}/comments")
    public Result<CommentResponse> addComment(
            @PathVariable Long postId,
            @Valid @RequestBody CommentRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(commentService.addComment(userId, postId, request));
    }

    @PostMapping("/{postId}/comments/{commentId}/report")
    public Result<Void> reportComment(
            @PathVariable Long postId,
            @PathVariable Long commentId,
            @Valid @RequestBody ReportRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        reportService.submitReport(userId, "comment", commentId, request);
        return Result.success(null);
    }
}
