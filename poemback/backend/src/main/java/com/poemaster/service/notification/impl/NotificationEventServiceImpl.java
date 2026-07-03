package com.poemaster.service.notification.impl;

import com.poemaster.dto.notification.NotificationResponse;
import com.poemaster.entity.interaction.Comment;
import com.poemaster.entity.interaction.Post;
import com.poemaster.entity.user.User;
import com.poemaster.mapper.interaction.CommentMapper;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.notification.NotificationEventService;
import com.poemaster.service.notification.NotificationService;
import com.poemaster.service.notification.NotificationWebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationEventServiceImpl implements NotificationEventService {

    private final NotificationService notificationService;
    private final NotificationWebSocketService webSocketService;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final UserMapper userMapper;

    private static final int MAX_CONTENT_LENGTH = 50;

    @Override
    @Async("notificationExecutor")
    public void onComment(Long commentId, Long postId, Long commenterId) {
        try {
            Post post = postMapper.selectById(postId);
            if (post == null) {
                return;
            }
            Long postAuthorId = post.getUserId();
            if (postAuthorId.equals(commenterId)) {
                return; // 自己评论自己的帖子不发通知
            }

            User commenter = userMapper.selectById(commenterId);
            String commenterName = commenter != null ? commenter.getNickname() : "匿名用户";

            notificationService.sendNotification(
                    postAuthorId,
                    "comment",
                    commenterName + " 评论了你的帖子",
                    truncate(post.getTitle()),
                    "post",
                    postId
            );

            webSocketService.pushNotification(postAuthorId,
                    buildResponse("comment", commenterName + " 评论了你的帖子",
                            truncate(post.getTitle()), "post", postId));
        } catch (Exception e) {
            log.error("发送评论通知失败: commentId={}, postId={}", commentId, postId, e);
        }
    }

    @Override
    @Async("notificationExecutor")
    public void onLike(Long likerId, String targetType, Long targetId) {
        try {
            Long targetAuthorId = resolveTargetAuthor(targetType, targetId);
            if (targetAuthorId == null || targetAuthorId.equals(likerId)) {
                return; // 自己点赞自己不发通知
            }

            User liker = userMapper.selectById(likerId);
            String likerName = liker != null ? liker.getNickname() : "匿名用户";
            String targetName = "post".equals(targetType) ? "帖子" : "评论";

            notificationService.sendNotification(
                    targetAuthorId,
                    "like",
                    likerName + " 赞了你的" + targetName,
                    "",
                    targetType,
                    targetId
            );

            webSocketService.pushNotification(targetAuthorId,
                    buildResponse("like", likerName + " 赞了你的" + targetName,
                            "", targetType, targetId));
        } catch (Exception e) {
            log.error("发送点赞通知失败: likerId={}, targetType={}, targetId={}", likerId, targetType, targetId, e);
        }
    }

    @Override
    @Async("notificationExecutor")
    public void onFollow(Long followerId, Long followingId) {
        try {
            if (followerId.equals(followingId)) {
                return;
            }

            User follower = userMapper.selectById(followerId);
            String followerName = follower != null ? follower.getNickname() : "匿名用户";

            notificationService.sendNotification(
                    followingId,
                    "follow",
                    followerName + " 关注了你",
                    "",
                    "user",
                    followerId
            );

            webSocketService.pushNotification(followingId,
                    buildResponse("follow", followerName + " 关注了你",
                            "", "user", followerId));
        } catch (Exception e) {
            log.error("发送关注通知失败: followerId={}, followingId={}", followerId, followingId, e);
        }
    }

    private Long resolveTargetAuthor(String targetType, Long targetId) {
        if ("post".equals(targetType)) {
            Post post = postMapper.selectById(targetId);
            return post != null ? post.getUserId() : null;
        } else if ("comment".equals(targetType)) {
            Comment comment = commentMapper.selectById(targetId);
            return comment != null ? comment.getUserId() : null;
        }
        return null;
    }

    private NotificationResponse buildResponse(String type, String title,
                                                String content, String targetType, Long targetId) {
        NotificationResponse response = new NotificationResponse();
        response.setType(type);
        response.setTitle(title);
        response.setContent(content);
        response.setTargetType(targetType);
        response.setTargetId(targetId);
        response.setIsRead(false);
        return response;
    }

    private String truncate(String content) {
        if (content == null) {
            return "";
        }
        return content.length() > MAX_CONTENT_LENGTH
                ? content.substring(0, MAX_CONTENT_LENGTH) + "..."
                : content;
    }
}
