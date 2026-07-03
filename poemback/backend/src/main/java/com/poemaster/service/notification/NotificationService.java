package com.poemaster.service.notification;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poemaster.dto.notification.NotificationResponse;

public interface NotificationService {

    /**
     * 发送通知。
     */
    @SuppressWarnings("checkstyle:ParameterNumber")
    void sendNotification(Long userId, String type, String title, String content,
                          String targetType, Long targetId);

    /**
     * 分页查询通知列表，按时间倒序。
     */
    IPage<NotificationResponse> listNotifications(Long userId, long page, long size);

    /**
     * 标记单条通知已读。
     */
    void markRead(Long userId, Long notificationId);

    /**
     * 标记全部通知已读。
     */
    void markAllRead(Long userId);

    /**
     * 获取未读通知数量。
     */
    Long getUnreadCount(Long userId);
}
