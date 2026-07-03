package com.poemaster.service.notification.impl;

import com.poemaster.entity.interaction.Comment;
import com.poemaster.entity.interaction.Post;
import com.poemaster.entity.user.User;
import com.poemaster.mapper.interaction.CommentMapper;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.notification.NotificationService;
import com.poemaster.service.notification.NotificationWebSocketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationEventServiceImplTest {

    @Mock
    private NotificationService notificationService;
    @Mock
    private NotificationWebSocketService webSocketService;
    @Mock
    private PostMapper postMapper;
    @Mock
    private CommentMapper commentMapper;
    @Mock
    private UserMapper userMapper;

    private NotificationEventServiceImpl eventService;

    @BeforeEach
    void setUp() {
        eventService = new NotificationEventServiceImpl(
                notificationService, webSocketService, postMapper, commentMapper, userMapper);
    }

    @Test
    void onComment_shouldNotifyPostAuthor() {
        Post post = new Post();
        post.setId(10L);
        post.setUserId(2L);
        post.setTitle("测试帖子");

        User commenter = new User();
        commenter.setId(1L);
        commenter.setNickname("评论者");

        when(postMapper.selectById(10L)).thenReturn(post);
        when(userMapper.selectById(1L)).thenReturn(commenter);

        eventService.onComment(100L, 10L, 1L);

        ArgumentCaptor<Long> userIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<String> typeCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> titleCaptor = ArgumentCaptor.forClass(String.class);

        verify(notificationService).sendNotification(
                userIdCaptor.capture(), typeCaptor.capture(), titleCaptor.capture(),
                anyString(), eq("post"), eq(10L));

        assertEquals(2L, userIdCaptor.getValue());
        assertEquals("comment", typeCaptor.getValue());
        assertEquals("评论者 评论了你的帖子", titleCaptor.getValue());

        ArgumentCaptor<com.poemaster.dto.notification.NotificationResponse> wsCaptor =
                ArgumentCaptor.forClass(com.poemaster.dto.notification.NotificationResponse.class);
        verify(webSocketService).pushNotification(eq(2L), wsCaptor.capture());
        assertEquals("comment", wsCaptor.getValue().getType());
    }

    @Test
    void onComment_selfComment_shouldNotNotify() {
        Post post = new Post();
        post.setId(10L);
        post.setUserId(1L);

        when(postMapper.selectById(10L)).thenReturn(post);

        eventService.onComment(100L, 10L, 1L);

        verify(notificationService, never()).sendNotification(any(), any(), any(), any(), any(), any());
    }

    @Test
    void onComment_postNotFound_shouldNotNotify() {
        when(postMapper.selectById(10L)).thenReturn(null);

        eventService.onComment(100L, 10L, 1L);

        verify(notificationService, never()).sendNotification(any(), any(), any(), any(), any(), any());
    }

    @Test
    void onLike_post_shouldNotifyPostAuthor() {
        Post post = new Post();
        post.setId(20L);
        post.setUserId(3L);

        User liker = new User();
        liker.setId(1L);
        liker.setNickname("点赞者");

        when(postMapper.selectById(20L)).thenReturn(post);
        when(userMapper.selectById(1L)).thenReturn(liker);

        eventService.onLike(1L, "post", 20L);

        verify(notificationService).sendNotification(
                eq(3L), eq("like"), eq("点赞者 赞了你的帖子"),
                eq(""), eq("post"), eq(20L));

        verify(webSocketService).pushNotification(eq(3L), any());
    }

    @Test
    void onLike_comment_shouldNotifyCommentAuthor() {
        Comment comment = new Comment();
        comment.setId(30L);
        comment.setUserId(4L);

        User liker = new User();
        liker.setId(1L);
        liker.setNickname("点赞者");

        when(commentMapper.selectById(30L)).thenReturn(comment);
        when(userMapper.selectById(1L)).thenReturn(liker);

        eventService.onLike(1L, "comment", 30L);

        verify(notificationService).sendNotification(
                eq(4L), eq("like"), eq("点赞者 赞了你的评论"),
                eq(""), eq("comment"), eq(30L));

        verify(webSocketService).pushNotification(eq(4L), any());
    }

    @Test
    void onLike_selfLike_shouldNotNotify() {
        Post post = new Post();
        post.setId(20L);
        post.setUserId(1L);

        when(postMapper.selectById(20L)).thenReturn(post);

        eventService.onLike(1L, "post", 20L);

        verify(notificationService, never()).sendNotification(any(), any(), any(), any(), any(), any());
    }

    @Test
    void onFollow_shouldNotifyFollowing() {
        User follower = new User();
        follower.setId(1L);
        follower.setNickname("关注者");

        when(userMapper.selectById(1L)).thenReturn(follower);

        eventService.onFollow(1L, 2L);

        verify(notificationService).sendNotification(
                eq(2L), eq("follow"), eq("关注者 关注了你"),
                eq(""), eq("user"), eq(1L));

        verify(webSocketService).pushNotification(eq(2L), any());
    }

    @Test
    void onFollow_selfFollow_shouldNotNotify() {
        eventService.onFollow(1L, 1L);

        verify(notificationService, never()).sendNotification(any(), any(), any(), any(), any(), any());
    }

    @Test
    void onComment_exception_shouldNotThrow() {
        when(postMapper.selectById(10L)).thenThrow(new RuntimeException("DB error"));

        assertDoesNotThrow(() -> eventService.onComment(100L, 10L, 1L));
        verify(notificationService, never()).sendNotification(any(), any(), any(), any(), any(), any());
    }

    @Test
    void onLike_exception_shouldNotThrow() {
        when(postMapper.selectById(20L)).thenThrow(new RuntimeException("DB error"));

        assertDoesNotThrow(() -> eventService.onLike(1L, "post", 20L));
        verify(notificationService, never()).sendNotification(any(), any(), any(), any(), any(), any());
    }

    @Test
    void onFollow_exception_shouldNotThrow() {
        when(userMapper.selectById(1L)).thenThrow(new RuntimeException("DB error"));

        assertDoesNotThrow(() -> eventService.onFollow(1L, 2L));
        verify(notificationService, never()).sendNotification(any(), any(), any(), any(), any(), any());
    }
}
