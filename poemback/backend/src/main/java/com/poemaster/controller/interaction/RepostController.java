package com.poemaster.controller.interaction;

import com.poemaster.dto.Result;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.interaction.RepostRequest;
import com.poemaster.dto.interaction.RepostResponse;
import com.poemaster.service.interaction.RepostService;
import com.poemaster.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/interactions/reposts")
@RequiredArgsConstructor
public class RepostController {

    private final RepostService repostService;

    @PostMapping
    public Result<RepostResponse> repost(@Valid @RequestBody RepostRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(repostService.repost(userId, request));
    }

    @DeleteMapping("/{repostId}")
    public Result<Void> deleteRepost(@PathVariable Long repostId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        repostService.deleteRepost(userId, repostId);
        return Result.success(null);
    }

    @GetMapping("/posts/{postId}")
    public Result<PageResult<RepostResponse>> listRepostsByPost(
            @PathVariable Long postId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(repostService.listRepostsByPost(postId, page, size));
    }

    @GetMapping("/me")
    public Result<PageResult<RepostResponse>> listMyReposts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(repostService.listMyReposts(userId, page, size));
    }
}
