package com.poemaster.controller.message;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poemaster.dto.Result;
import com.poemaster.dto.message.PrivateMessageRequest;
import com.poemaster.dto.message.PrivateMessageResponse;
import com.poemaster.service.message.PrivateMessageService;
import com.poemaster.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author PoemasterTeam
 */
@RestController
@RequestMapping("/api/v1/messages")
@RequiredArgsConstructor
public class PrivateMessageController {

    private final PrivateMessageService privateMessageService;

    @PostMapping
    public Result<PrivateMessageResponse> sendMessage(@Valid @RequestBody PrivateMessageRequest request) {
        Long fromUserId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(privateMessageService.sendMessage(
                fromUserId, request.getToUserId(), request.getContent()));
    }

    @GetMapping("/conversation/{peerUserId}")
    public Result<IPage<PrivateMessageResponse>> getConversation(
            @PathVariable Long peerUserId,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(privateMessageService.getConversation(userId, peerUserId, page, size));
    }

    @GetMapping("/conversations")
    public Result<List<PrivateMessageResponse>> listConversations() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(privateMessageService.listConversations(userId));
    }

    @PostMapping("/{messageId}/read")
    public Result<Void> markRead(@PathVariable Long messageId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        privateMessageService.markRead(userId, messageId);
        return Result.success(null);
    }

    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(privateMessageService.getUnreadCount(userId));
    }

    @DeleteMapping("/conversations/{userId}")
    public Result<Void> deleteConversation(@PathVariable Long userId) {
        Long currentUserId = SecurityUtil.getCurrentUserIdOrThrow();
        privateMessageService.deleteConversation(currentUserId, userId);
        return Result.success(null);
    }
}
