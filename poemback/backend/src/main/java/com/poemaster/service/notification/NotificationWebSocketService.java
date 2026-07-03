package com.poemaster.service.notification;

import com.poemaster.dto.notification.NotificationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
 * WebSocket 通知推送服务。
 * 通过 STOMP 向指定用户的订阅频道推送实时通知。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationWebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    private static final String NOTIFICATION_TOPIC_PREFIX = "/topic/notifications/";

    /**
     * 向指定用户推送通知。
     *
     * @param userId 目标用户ID
     * @param notification 通知内容
     */
    public void pushNotification(Long userId, NotificationResponse notification) {
        if (userId == null || notification == null) {
            return;
        }
        String destination = NOTIFICATION_TOPIC_PREFIX + userId;
        try {
            messagingTemplate.convertAndSend(destination, notification);
            log.debug("WebSocket 通知已推送: userId={}, type={}", userId, notification.getType());
        } catch (Exception e) {
            log.error("WebSocket 通知推送失败: userId={}", userId, e);
        }
    }
}
