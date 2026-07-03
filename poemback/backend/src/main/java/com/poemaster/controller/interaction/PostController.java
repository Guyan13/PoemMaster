package com.poemaster.controller.interaction;

import com.poemaster.dto.Result;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.interaction.PostRequest;
import com.poemaster.dto.interaction.PostResponse;
import com.poemaster.dto.report.ReportRequest;
import com.poemaster.service.interaction.PostService;
import com.poemaster.service.report.ReportService;
import com.poemaster.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/interactions/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final ReportService reportService;

    @GetMapping
    public Result<PageResult<PostResponse>> listPosts(
            @RequestParam(defaultValue = "time") String sortBy,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(postService.listPosts(sortBy, page, size));
    }

    @GetMapping("/{postId}")
    public Result<PostResponse> getPost(@PathVariable Long postId) {
        return Result.success(postService.getPostDetail(postId));
    }

    @PostMapping
    public Result<PostResponse> createPost(@Valid @RequestBody PostRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(postService.createPost(userId, request));
    }

    @PutMapping("/{postId}")
    public Result<PostResponse> updatePost(@PathVariable Long postId, @Valid @RequestBody PostRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(postService.updatePost(userId, postId, request));
    }

    @DeleteMapping("/{postId}")
    public Result<Void> deletePost(@PathVariable Long postId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        postService.deletePost(userId, postId);
        return Result.success(null);
    }

    @PostMapping("/{postId}/report")
    public Result<Void> reportPost(@PathVariable Long postId, @Valid @RequestBody ReportRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        reportService.submitReport(userId, "post", postId, request);
        return Result.success(null);
    }
}
