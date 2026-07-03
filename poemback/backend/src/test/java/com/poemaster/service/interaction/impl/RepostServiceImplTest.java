package com.poemaster.service.interaction.impl;

import com.poemaster.dto.interaction.RepostRequest;
import com.poemaster.dto.interaction.RepostResponse;
import com.poemaster.entity.interaction.Post;
import com.poemaster.entity.interaction.PostRepost;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.mapper.interaction.PostRepostMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RepostServiceImplTest {

    @Mock
    private PostRepostMapper postRepostMapper;

    @Mock
    private PostMapper postMapper;

    @InjectMocks
    private RepostServiceImpl repostService;

    @Test
    void repost_success() {
        Post post = new Post();
        post.setId(1L);
        post.setStatus("approved");
        post.setDeleted(0);

        when(postMapper.selectById(1L)).thenReturn(post);
        when(postRepostMapper.insert(any(PostRepost.class))).thenAnswer(inv -> {
            PostRepost r = inv.getArgument(0);
            r.setId(100L);
            return 1;
        });

        RepostRequest request = new RepostRequest();
        request.setOriginalPostId(1L);
        request.setComment("转发了");

        RepostResponse response = repostService.repost(2L, request);

        assertNotNull(response);
        assertEquals(100L, response.getId());
        verify(postRepostMapper).insert(any(PostRepost.class));
        verify(postMapper).update(any(), any());
    }

    @Test
    void repost_postNotFound_throws404() {
        when(postMapper.selectById(1L)).thenReturn(null);

        RepostRequest request = new RepostRequest();
        request.setOriginalPostId(1L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> repostService.repost(2L, request));
        assertEquals(404, ex.getCode());
    }

    @Test
    void repost_postNotApproved_throws403() {
        Post post = new Post();
        post.setId(1L);
        post.setStatus("submitted");
        post.setDeleted(0);

        when(postMapper.selectById(1L)).thenReturn(post);

        RepostRequest request = new RepostRequest();
        request.setOriginalPostId(1L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> repostService.repost(2L, request));
        assertEquals(403, ex.getCode());
    }

    @Test
    void deleteRepost_success() {
        PostRepost repost = new PostRepost();
        repost.setId(100L);
        repost.setUserId(1L);
        repost.setOriginalPostId(2L);
        repost.setDeleted(0);

        when(postRepostMapper.selectById(100L)).thenReturn(repost);

        repostService.deleteRepost(1L, 100L);

        verify(postRepostMapper).deleteById(100L);
        verify(postMapper).update(any(), any());
    }

    @Test
    void deleteRepost_notOwner_throws403() {
        PostRepost repost = new PostRepost();
        repost.setId(100L);
        repost.setUserId(2L);
        repost.setDeleted(0);

        when(postRepostMapper.selectById(100L)).thenReturn(repost);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> repostService.deleteRepost(1L, 100L));
        assertEquals(403, ex.getCode());
    }

    @Test
    void deleteRepost_notFound_throws404() {
        when(postRepostMapper.selectById(100L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> repostService.deleteRepost(1L, 100L));
        assertEquals(404, ex.getCode());
    }
}
