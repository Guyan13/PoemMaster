package com.poemaster.service.review.impl;

import com.poemaster.entity.interaction.Post;
import com.poemaster.enums.ContentStatus;
import com.poemaster.enums.ContentType;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.interaction.CommentMapper;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.mapper.poetry.PoetryCreationMapper;
import com.poemaster.mapper.review.ContentReviewLogMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContentReviewServiceImplTest {

    @Mock
    private PostMapper postMapper;

    @Mock
    private CommentMapper commentMapper;

    @Mock
    private PoetryCreationMapper poetryCreationMapper;

    @Mock
    private ContentReviewLogMapper reviewLogMapper;

    @InjectMocks
    private ContentReviewServiceImpl contentReviewService;

    @Test
    void submit_success_updatesStatusAndSavesLog() {
        when(postMapper.update(any(), any())).thenReturn(1);

        contentReviewService.submit(ContentType.POST, 1L, 1L, "测试内容");

        verify(postMapper).update(any(), any());
        verify(reviewLogMapper).insert(any());
    }

    @Test
    void machineApprove_success_transitionsToApproved() {
        Post post = new Post();
        post.setId(1L);
        post.setStatus(ContentStatus.SUBMITTED.getCode());

        when(postMapper.selectById(1L)).thenReturn(post);
        when(postMapper.update(any(), any())).thenReturn(1);

        contentReviewService.machineApprove(ContentType.POST, 1L);

        verify(postMapper).update(any(), any());
        verify(reviewLogMapper).insert(any());
    }

    @Test
    void machineReject_success_transitionsToRejected() {
        Post post = new Post();
        post.setId(1L);
        post.setStatus(ContentStatus.SUBMITTED.getCode());

        when(postMapper.selectById(1L)).thenReturn(post);
        when(postMapper.update(any(), any())).thenReturn(1);

        contentReviewService.machineReject(ContentType.POST, 1L, "包含敏感词");

        verify(postMapper).update(any(), any());
        verify(reviewLogMapper).insert(any());
    }

    @Test
    void resubmit_success_updatesContentAndStatus() {
        Post post = new Post();
        post.setId(1L);
        post.setStatus(ContentStatus.REJECTED.getCode());
        post.setRejectedAt(LocalDateTime.now().minusHours(1));
        post.setReviewCount(0);
        post.setOriginalContent("原始内容原文");

        when(postMapper.selectById(1L)).thenReturn(post);
        when(postMapper.update(any(), any())).thenReturn(1);

        contentReviewService.resubmit(ContentType.POST, 1L, 1L, "全新内容完全不同");

        verify(postMapper).update(any(), any());
        verify(reviewLogMapper).insert(any());
    }

    @Test
    void resubmit_notRejected_throwsException() {
        Post post = new Post();
        post.setId(1L);
        post.setStatus(ContentStatus.SUBMITTED.getCode());

        when(postMapper.selectById(1L)).thenReturn(post);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> contentReviewService.resubmit(ContentType.POST, 1L, 1L, "新内容"));
        assertEquals("仅被驳回的内容可修改重提", ex.getMessage());
    }

    @Test
    void resubmit_exceeds72Hours_locksAndThrows() {
        Post post = new Post();
        post.setId(1L);
        post.setStatus(ContentStatus.REJECTED.getCode());
        post.setRejectedAt(LocalDateTime.now().minusHours(73));
        post.setReviewCount(0);
        post.setOriginalContent("原始内容");

        when(postMapper.selectById(1L)).thenReturn(post);
        when(postMapper.update(any(), any())).thenReturn(1);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> contentReviewService.resubmit(ContentType.POST, 1L, 1L, "新内容"));
        assertTrue(ex.getMessage().contains("已超过72小时修改期限"));
        verify(postMapper, atLeastOnce()).update(any(), any());
    }

    @Test
    void resubmit_exceedsMaxCount_locksAndThrows() {
        Post post = new Post();
        post.setId(1L);
        post.setStatus(ContentStatus.REJECTED.getCode());
        post.setRejectedAt(LocalDateTime.now().minusHours(1));
        post.setReviewCount(2);
        post.setOriginalContent("原始内容");

        when(postMapper.selectById(1L)).thenReturn(post);
        when(postMapper.update(any(), any())).thenReturn(1);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> contentReviewService.resubmit(ContentType.POST, 1L, 1L, "新内容"));
        assertTrue(ex.getMessage().contains("已达最大重提次数"));
        verify(postMapper, atLeastOnce()).update(any(), any());
    }

    @Test
    void resubmit_similarityTooHigh_throwsException() {
        Post post = new Post();
        post.setId(1L);
        post.setStatus(ContentStatus.REJECTED.getCode());
        post.setRejectedAt(LocalDateTime.now().minusHours(1));
        post.setReviewCount(0);
        post.setOriginalContent("床前明月光，疑是地上霜");

        when(postMapper.selectById(1L)).thenReturn(post);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> contentReviewService.resubmit(ContentType.POST, 1L, 1L,
                        "床前明月光，疑是地上霜"));
        assertTrue(ex.getMessage().contains("相似度过高"));
    }

    @Test
    void manualApprove_success_transitionsToApproved() {
        Post post = new Post();
        post.setId(1L);
        post.setStatus(ContentStatus.RESUBMITTED.getCode());

        when(postMapper.selectById(1L)).thenReturn(post);
        when(postMapper.update(any(), any())).thenReturn(1);

        contentReviewService.manualApprove(ContentType.POST, 1L, 99L, "符合规范");

        verify(postMapper).update(any(), any());
        verify(reviewLogMapper).insert(any());
    }

    @Test
    void manualReject_success_transitionsToRejected() {
        Post post = new Post();
        post.setId(1L);
        post.setStatus(ContentStatus.RESUBMITTED.getCode());
        post.setReviewCount(0);

        when(postMapper.selectById(1L)).thenReturn(post);
        when(postMapper.update(any(), any())).thenReturn(1);

        contentReviewService.manualReject(ContentType.POST, 1L, 99L, "仍不符合规范");

        verify(postMapper).update(any(), any());
        verify(reviewLogMapper).insert(any());
    }

    @Test
    void manualReject_thirdTime_locksAndThrows() {
        Post post = new Post();
        post.setId(1L);
        post.setStatus(ContentStatus.RESUBMITTED.getCode());
        post.setReviewCount(2);

        when(postMapper.selectById(1L)).thenReturn(post);
        when(postMapper.update(any(), any())).thenReturn(1);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> contentReviewService.manualReject(ContentType.POST, 1L, 99L, "第3次驳回"));
        assertTrue(ex.getMessage().contains("永久锁定"));
        verify(postMapper, atLeastOnce()).update(any(), any());
    }

    @Test
    void transition_wrongStatus_throwsException() {
        Post post = new Post();
        post.setId(1L);
        post.setStatus(ContentStatus.APPROVED.getCode());

        when(postMapper.selectById(1L)).thenReturn(post);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> contentReviewService.machineApprove(ContentType.POST, 1L));
        assertTrue(ex.getMessage().contains("当前状态不允许此操作"));
    }
}
