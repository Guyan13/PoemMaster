package com.poemaster.controller.interaction;

import com.poemaster.dto.Result;
import com.poemaster.service.interaction.LikeService;
import com.poemaster.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/interactions/posts")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    @PostMapping("/{postId}/likes")
    public Result<Void> like(@PathVariable Long postId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        likeService.like(userId, "post", postId);
        return Result.success(null);
    }

    @DeleteMapping("/{postId}/likes")
    public Result<Void> unlike(@PathVariable Long postId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        likeService.unlike(userId, "post", postId);
        return Result.success(null);
    }
}
