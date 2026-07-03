package com.poemaster.controller.notification;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poemaster.dto.Result;
import com.poemaster.dto.notification.NotificationResponse;
import com.poemaster.service.notification.NotificationService;
import com.poemaster.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/interactions/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public Result<IPage<NotificationResponse>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(notificationService.listNotifications(userId, page, size));
    }

    @PutMapping("/{id}/read")
    public Result<Void> markRead(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        notificationService.markRead(userId, id);
        return Result.success(null);
    }

    @PutMapping("/read-all")
    public Result<Void> markAllRead() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        notificationService.markAllRead(userId);
        return Result.success(null);
    }

    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(notificationService.getUnreadCount(userId));
    }
}
