package com.poemaster.service.interaction.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.interaction.CommentRequest;
import com.poemaster.dto.interaction.CommentResponse;
import com.poemaster.entity.interaction.Comment;
import com.poemaster.entity.interaction.Post;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.interaction.CommentMapper;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.mapper.poetry.PoetryCreationMapper;
import com.poemaster.service.notification.NotificationEventService;
import com.poemaster.service.review.ContentReviewService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {

    @Mock
    private CommentMapper commentMapper;

    @Mock
    private PostMapper postMapper;

    @Mock
    private ContentReviewService contentReviewService;

    @Mock
    private PoetryCreationMapper poetryCreationMapper;

    @Mock
    private NotificationEventService notificationEventService;

    @InjectMocks
    private CommentServiceImpl commentService;

    @Test
    void listComments_returnsPagedResult() {
        Comment comment = new Comment();
        comment.setId(1L);
        comment.setPostId(10L);
        comment.setContent("好诗！");

        Page<Comment> pageResult = new Page<>(1, 10);
        pageResult.setRecords(List.of(comment));
        pageResult.setTotal(1);

        when(commentMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(pageResult);

        PageResult<CommentResponse> result = commentService.listComments(10L, 1, 10);

        assertNotNull(result);
        assertEquals(1, result.getList().size());
        assertEquals("好诗！", result.getList().get(0).getContent());
    }

    @Test
    void addComment_success_savesCommentAndUpdatesPost() {
        Post post = new Post();
        post.setId(10L);
        post.setDeleted(0);

        when(postMapper.selectById(10L)).thenReturn(post);
        when(commentMapper.insert(any(Comment.class))).thenAnswer(inv -> {
            Comment c = inv.getArgument(0);
            c.setId(100L);
            return 1;
        });

        CommentRequest request = new CommentRequest();
        request.setContent("妙笔生花");

        CommentResponse response = commentService.addComment(1L, 10L, request);

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("妙笔生花", response.getContent());
        assertEquals(10L, response.getPostId());
        verify(postMapper).update(eq(null), any());
    }

    @Test
    void addComment_postNotFound_throwsException() {
        when(postMapper.selectById(999L)).thenReturn(null);

        CommentRequest request = new CommentRequest();
        request.setContent("test");

        assertThrows(BusinessException.class,
                () -> commentService.addComment(1L, 999L, request));
    }

    @Test
    void addComment_postDeleted_throwsException() {
        Post post = new Post();
        post.setId(10L);
        post.setDeleted(1);

        when(postMapper.selectById(10L)).thenReturn(post);

        CommentRequest request = new CommentRequest();
        request.setContent("test");

        assertThrows(BusinessException.class,
                () -> commentService.addComment(1L, 10L, request));
    }
}
