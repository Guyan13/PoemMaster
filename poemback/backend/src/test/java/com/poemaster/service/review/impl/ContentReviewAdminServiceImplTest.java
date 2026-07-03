package com.poemaster.service.review.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.entity.interaction.Comment;
import com.poemaster.entity.interaction.Post;
import com.poemaster.entity.poetry.PoetryCreation;
import com.poemaster.enums.ContentStatus;
import com.poemaster.enums.ContentType;
import com.poemaster.mapper.interaction.CommentMapper;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.mapper.poetry.PoetryCreationMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContentReviewAdminServiceImplTest {

    @Mock
    private PostMapper postMapper;

    @Mock
    private CommentMapper commentMapper;

    @Mock
    private PoetryCreationMapper poetryCreationMapper;

    @InjectMocks
    private ContentReviewAdminServiceImpl contentReviewAdminService;

    @Test
    void listPendingMachineReviews_postOnly_success() {
        Post post = new Post();
        post.setId(1L);
        post.setUserId(1L);
        post.setTitle("测试");
        post.setContent("内容");
        post.setStatus(ContentStatus.SUBMITTED.getCode());

        Page<Post> page = new Page<>(1, 10);
        page.setRecords(List.of(post));
        page.setTotal(1);

        when(postMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(page);

        List<Map<String, Object>> result = contentReviewAdminService.listPendingMachineReviews(ContentType.POST, 1, 10);

        assertEquals(1, result.size());
        assertEquals("post", result.get(0).get("type"));
    }

    @Test
    void listPendingManualReviews_comment_success() {
        Comment comment = new Comment();
        comment.setId(1L);
        comment.setUserId(1L);
        comment.setPostId(10L);
        comment.setContent("评论内容");
        comment.setStatus(ContentStatus.RESUBMITTED.getCode());

        Page<Comment> page = new Page<>(1, 10);
        page.setRecords(List.of(comment));
        page.setTotal(1);

        when(commentMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(page);

        List<Map<String, Object>> result = contentReviewAdminService.listPendingManualReviews(ContentType.COMMENT, 1, 10);

        assertEquals(1, result.size());
        assertEquals("comment", result.get(0).get("type"));
        assertEquals(0, result.get(0).get("reviewCount"));
    }

    @Test
    void listPendingMachineReviews_allTypes_success() {
        Post post = new Post();
        post.setId(1L);
        post.setUserId(1L);
        post.setStatus(ContentStatus.SUBMITTED.getCode());

        Page<Post> postPage = new Page<>(1, 10);
        postPage.setRecords(List.of(post));

        when(postMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(postPage);
        when(commentMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(new Page<>());
        when(poetryCreationMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(new Page<>());

        List<Map<String, Object>> result = contentReviewAdminService.listPendingMachineReviews(null, 1, 10);

        assertEquals(1, result.size());
    }
}
