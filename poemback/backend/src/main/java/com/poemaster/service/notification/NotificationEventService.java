package com.poemaster.service.notification;

/**
 * 通知事件服务接口。
 * 业务操作完成后通过事件方式触发通知，解耦业务逻辑与通知发送。
 */
public interface NotificationEventService {

    /**
     * 评论事件：通知帖子作者。
     */
    void onComment(Long commentId, Long postId, Long commenterId);

    /**
     * 点赞事件：通知被点赞对象的作者。
     */
    void onLike(Long likerId, String targetType, Long targetId);

    /**
     * 关注事件：通知被关注者。
     */
    void onFollow(Long followerId, Long followingId);
}
