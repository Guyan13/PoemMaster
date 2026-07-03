package com.poemaster.service.interaction.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.entity.interaction.Like;
import com.poemaster.mapper.interaction.CommentMapper;
import com.poemaster.mapper.interaction.LikeMapper;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.mapper.poetry.PoetryCreationMapper;
import com.poemaster.service.notification.NotificationEventService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LikeServiceImplTest {

    @Mock
    private LikeMapper likeMapper;

    @Mock
    private PostMapper postMapper;

    @Mock
    private CommentMapper commentMapper;

    @Mock
    private PoetryCreationMapper poetryCreationMapper;

    @Mock
    private NotificationEventService notificationEventService;

    @InjectMocks
    private LikeServiceImpl likeService;

    @Test
    void like_firstTime_insertsLikeAndIncrementsPost() {
        when(likeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(likeMapper.insert(any(Like.class))).thenReturn(1);

        likeService.like(1L, "post", 10L);

        verify(likeMapper).insert(any(Like.class));
        verify(postMapper).update(eq(null), any());
    }

    @Test
    void like_alreadyLiked_isIdempotent() {
        Like exist = new Like();
        exist.setId(100L);
        exist.setUserId(1L);
        exist.setTargetType("post");
        exist.setTargetId(10L);

        when(likeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(exist);

        likeService.like(1L, "post", 10L);

        verify(likeMapper, never()).insert(any());
        verify(postMapper, never()).update(eq(null), any());
    }

    @Test
    void like_commentTarget_incrementsComment() {
        when(likeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(likeMapper.insert(any(Like.class))).thenReturn(1);

        likeService.like(1L, "comment", 20L);

        verify(likeMapper).insert(any(Like.class));
        verify(commentMapper).update(eq(null), any());
        verify(postMapper, never()).update(eq(null), any());
    }

    @Test
    void unlike_existingLike_deletesAndDecrementsPost() {
        Like exist = new Like();
        exist.setId(100L);
        exist.setUserId(1L);
        exist.setTargetType("post");
        exist.setTargetId(10L);

        when(likeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(exist);

        likeService.unlike(1L, "post", 10L);

        verify(likeMapper).deleteById(eq(100L));
        verify(postMapper).update(eq(null), any());
    }

    @Test
    void unlike_notLiked_isIdempotent() {
        when(likeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        likeService.unlike(1L, "post", 10L);

        verify(likeMapper, never()).deleteById(any(Long.class));
        verify(postMapper, never()).update(eq(null), any());
    }

    @Test
    void unlike_commentTarget_decrementsComment() {
        Like exist = new Like();
        exist.setId(100L);

        when(likeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(exist);

        likeService.unlike(1L, "comment", 20L);

        verify(likeMapper).deleteById(eq(100L));
        verify(commentMapper).update(eq(null), any());
        verify(postMapper, never()).update(eq(null), any());
    }

    @Test
    void hasLiked_existing_returnsTrue() {
        Like exist = new Like();
        exist.setId(100L);

        when(likeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(exist);

        assertTrue(likeService.hasLiked(1L, "post", 10L));
    }

    @Test
    void hasLiked_notExisting_returnsFalse() {
        when(likeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        assertFalse(likeService.hasLiked(1L, "post", 10L));
    }
}
