package com.poemaster.service.admin.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.admin.AdminPostDTO;
import com.poemaster.dto.common.PageResult;
import com.poemaster.entity.interaction.Post;
import com.poemaster.entity.user.User;
import com.poemaster.enums.ContentStatus;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.admin.AdminPostService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminPostServiceImplTest {

    @Mock
    private PostMapper postMapper;
    @Mock
    private UserMapper userMapper;

    private AdminPostService adminPostService;

    @BeforeEach
    void setUp() {
        adminPostService = new AdminPostServiceImpl(postMapper, userMapper);
    }

    @Test
    void listPosts_success() {
        Post p1 = new Post();
        p1.setId(1L);
        p1.setUserId(1L);
        p1.setTitle("测试标题");
        p1.setStatus(ContentStatus.SUBMITTED.getCode());
        p1.setDeleted(0);

        Page<Post> pageResult = new Page<>(1, 20);
        pageResult.setRecords(List.of(p1));
        pageResult.setTotal(1L);
        when(postMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(pageResult);

        User u1 = new User();
        u1.setId(1L);
        u1.setUsername("alice");
        u1.setNickname("Alice");
        when(userMapper.selectBatchIds(List.of(1L))).thenReturn(List.of(u1));

        PageResult<AdminPostDTO> result = adminPostService.listPosts(1, 20, null);

        assertNotNull(result);
        assertEquals(1, result.getList().size());
        assertEquals("alice", result.getList().get(0).getUsername());
    }

    @Test
    void reviewPost_approve_success() {
        Post post = new Post();
        post.setId(1L);
        post.setStatus(ContentStatus.SUBMITTED.getCode());
        post.setDeleted(0);
        when(postMapper.selectById(1L)).thenReturn(post);

        adminPostService.reviewPost(1L, "approve", "通过", 1L);

        assertEquals(ContentStatus.APPROVED.getCode(), post.getStatus());
        verify(postMapper).updateById(post);
    }

    @Test
    void reviewPost_reject_success() {
        Post post = new Post();
        post.setId(1L);
        post.setStatus(ContentStatus.SUBMITTED.getCode());
        post.setReviewCount(0);
        post.setDeleted(0);
        when(postMapper.selectById(1L)).thenReturn(post);

        adminPostService.reviewPost(1L, "reject", "不符合规范", 1L);

        assertEquals(ContentStatus.REJECTED.getCode(), post.getStatus());
        assertEquals(1, post.getReviewCount());
        assertNotNull(post.getRejectedAt());
        verify(postMapper).updateById(post);
    }

    @Test
    void reviewPost_notFound_throws() {
        when(postMapper.selectById(1L)).thenReturn(null);
        assertThrows(BusinessException.class, () -> adminPostService.reviewPost(1L, "approve", "", 1L));
    }

    @Test
    void reviewPost_invalidAction_throws() {
        Post post = new Post();
        post.setId(1L);
        post.setStatus(ContentStatus.SUBMITTED.getCode());
        post.setDeleted(0);
        when(postMapper.selectById(1L)).thenReturn(post);

        assertThrows(BusinessException.class, () -> adminPostService.reviewPost(1L, "invalid", "", 1L));
    }

    @Test
    void reviewPost_statusNotReviewable_throws() {
        Post post = new Post();
        post.setId(1L);
        post.setStatus(ContentStatus.APPROVED.getCode());
        post.setDeleted(0);
        when(postMapper.selectById(1L)).thenReturn(post);

        assertThrows(BusinessException.class, () -> adminPostService.reviewPost(1L, "approve", "", 1L));
    }
}
