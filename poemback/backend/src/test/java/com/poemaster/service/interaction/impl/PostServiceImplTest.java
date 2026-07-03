package com.poemaster.service.interaction.impl;


import com.poemaster.dto.interaction.PostRequest;
import com.poemaster.dto.interaction.PostResponse;
import com.poemaster.entity.interaction.Post;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.service.review.ContentReviewService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceImplTest {

    @Mock
    private PostMapper postMapper;

    @Mock
    private ContentReviewService contentReviewService;

    @InjectMocks
    private PostServiceImpl postService;

    @Test
    void createPost_success() {
        PostRequest request = new PostRequest();
        request.setPostType("text");
        request.setTitle("测试标题");
        request.setContent("测试内容");

        when(postMapper.insert(any(Post.class))).thenAnswer(inv -> {
            Post p = inv.getArgument(0);
            p.setId(1L);
            return 1;
        });

        PostResponse response = postService.createPost(1L, request);

        assertNotNull(response);
        assertEquals("测试标题", response.getTitle());
        verify(postMapper).insert(any(Post.class));
    }

    @Test
    void deletePost_notOwner_throws() {
        Post post = new Post();
        post.setId(1L);
        post.setUserId(2L);
        post.setDeleted(0);

        when(postMapper.selectById(1L)).thenReturn(post);

        assertThrows(BusinessException.class, () -> postService.deletePost(1L, 1L));
    }
}
