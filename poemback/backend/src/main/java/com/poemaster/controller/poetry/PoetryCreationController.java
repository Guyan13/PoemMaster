package com.poemaster.controller.poetry;

import com.poemaster.dto.Result;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.interaction.CommentRequest;
import com.poemaster.dto.interaction.CommentResponse;
import com.poemaster.dto.poetry.CreationRequest;
import com.poemaster.dto.poetry.CreationResponse;
import com.poemaster.service.interaction.CommentService;
import com.poemaster.service.interaction.LikeService;
import com.poemaster.service.poetry.PoetryCreationService;
import com.poemaster.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/poetry/creations")
@RequiredArgsConstructor
public class PoetryCreationController {

    private final PoetryCreationService poetryCreationService;
    private final LikeService likeService;
    private final CommentService commentService;

    @GetMapping("/themes")
    public Result<List<String>> getThemes() {
        return Result.success(poetryCreationService.getThemes());
    }

    @GetMapping("/{id}")
    public Result<CreationResponse> getById(@PathVariable Long id) {
        return Result.success(poetryCreationService.getById(id));
    }

    @PostMapping
    public Result<CreationResponse> create(@Valid @RequestBody CreationRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(poetryCreationService.create(userId, request));
    }

    @PostMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        poetryCreationService.publish(userId, id);
        return Result.success(null);
    }

    @PostMapping("/{id}/ai-review")
    public Result<Void> triggerAiReview(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        poetryCreationService.triggerAiReview(userId, id);
        return Result.success(null);
    }

    @PostMapping("/{id}/like")
    public Result<Void> like(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        likeService.like(userId, "poetry_creation", id);
        return Result.success(null);
    }

    @DeleteMapping("/{id}/like")
    public Result<Void> unlike(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        likeService.unlike(userId, "poetry_creation", id);
        return Result.success(null);
    }

    @GetMapping("/{id}/comments")
    public Result<PageResult<CommentResponse>> listComments(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(commentService.listComments("poetry_creation", id, page, size));
    }

    @PostMapping("/{id}/comments")
    public Result<CommentResponse> addComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(commentService.addComment(userId, id, "poetry_creation", request));
    }

    @GetMapping("/{id}/has-liked")
    public Result<Boolean> hasLiked(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(likeService.hasLiked(userId, "poetry_creation", id));
    }
}
