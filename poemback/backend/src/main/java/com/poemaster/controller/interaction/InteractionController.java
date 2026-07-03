package com.poemaster.controller.interaction;

import com.poemaster.dto.Result;
import com.poemaster.service.interaction.CommentService;
import com.poemaster.service.interaction.InteractionService;
import com.poemaster.service.interaction.LikeService;
import com.poemaster.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/interactions")
@RequiredArgsConstructor
public class InteractionController {

    private final InteractionService interactionService;
    private final LikeService likeService;
    private final CommentService commentService;

    @PostMapping("/posts/{postId}/share")
    public Result<Map<String, Object>> sharePost(@PathVariable String postId) {
        return Result.success(interactionService.sharePost(postId));
    }

    @PostMapping("/comments/{id}/likes")
    public Result<Void> likeComment(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        likeService.like(userId, "comment", id);
        return Result.success(null);
    }

    @DeleteMapping("/comments/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        commentService.deleteComment(userId, id);
        return Result.success(null);
    }

    @GetMapping("/search")
    public Result<Object> searchPosts(@RequestParam String keyword) {
        return Result.success(interactionService.searchPosts(keyword));
    }
}
