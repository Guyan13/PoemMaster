package com.poemaster.service.interaction.impl;

import com.poemaster.dto.interaction.PostRequest;
import com.poemaster.dto.interaction.PostResponse;
import com.poemaster.entity.interaction.Post;
import com.poemaster.enums.ContentStatus;
import com.poemaster.enums.ContentType;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.service.review.ContentReviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceImplMultimediaTest {

    @Mock
    private PostMapper postMapper;
    @Mock
    private ContentReviewService contentReviewService;

    private PostServiceImpl postService;

    @BeforeEach
    void setUp() {
        postService = new PostServiceImpl(postMapper, contentReviewService);
    }

    @Test
    void createPost_textWithMediaUrls_throws() {
        PostRequest request = new PostRequest();
        request.setPostType("text");
        request.setContent("hello");
        request.setMediaUrls("http://oss.com/1.jpg");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> postService.createPost(1L, request));
        assertEquals(400, ex.getCode());
        assertTrue(ex.getMessage().contains("纯文本帖不支持上传媒体文件"));
    }

    @Test
    void createPost_audioWithoutMediaUrls_throws() {
        PostRequest request = new PostRequest();
        request.setPostType("audio");
        request.setContent("hello");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> postService.createPost(1L, request));
        assertEquals(400, ex.getCode());
        assertTrue(ex.getMessage().contains("音频/图片帖必须提供媒体文件地址"));
    }

    @Test
    void createPost_imageWithoutMediaUrls_throws() {
        PostRequest request = new PostRequest();
        request.setPostType("image");
        request.setContent("hello");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> postService.createPost(1L, request));
        assertEquals(400, ex.getCode());
        assertTrue(ex.getMessage().contains("音频/图片帖必须提供媒体文件地址"));
    }

    @Test
    void createPost_text_success() {
        PostRequest request = new PostRequest();
        request.setPostType("text");
        request.setContent("纯文本内容");

        when(postMapper.insert(any(Post.class))).thenAnswer(inv -> {
            Post p = inv.getArgument(0);
            p.setId(100L);
            return 1;
        });

        PostResponse response = postService.createPost(1L, request);

        assertNotNull(response);
        assertEquals(100L, response.getId());

        ArgumentCaptor<Post> postCaptor = ArgumentCaptor.forClass(Post.class);
        verify(postMapper).insert(postCaptor.capture());
        Post saved = postCaptor.getValue();
        assertEquals("text", saved.getPostType());
        assertEquals("纯文本内容", saved.getContent());
        assertEquals(ContentStatus.SUBMITTED.getCode(), saved.getStatus());

        verify(contentReviewService).submit(eq(ContentType.POST), eq(100L), eq(1L), eq("纯文本内容"));
    }

    @Test
    void createPost_image_success() {
        PostRequest request = new PostRequest();
        request.setPostType("image");
        request.setContent("图片描述");
        request.setMediaUrls("http://oss.com/1.jpg,http://oss.com/2.jpg");

        when(postMapper.insert(any(Post.class))).thenAnswer(inv -> {
            Post p = inv.getArgument(0);
            p.setId(200L);
            return 1;
        });

        PostResponse response = postService.createPost(1L, request);

        assertNotNull(response);
        assertEquals(200L, response.getId());

        verify(contentReviewService).submit(eq(ContentType.POST), eq(200L), eq(1L),
                eq("图片描述 | 媒体: http://oss.com/1.jpg,http://oss.com/2.jpg"));
    }

    @Test
    void createPost_audio_success() {
        PostRequest request = new PostRequest();
        request.setPostType("audio");
        request.setContent("");
        request.setMediaUrls("http://oss.com/audio.mp3");

        when(postMapper.insert(any(Post.class))).thenAnswer(inv -> {
            Post p = inv.getArgument(0);
            p.setId(300L);
            return 1;
        });

        PostResponse response = postService.createPost(1L, request);

        assertNotNull(response);
        verify(contentReviewService).submit(eq(ContentType.POST), eq(300L), eq(1L),
                eq("媒体: http://oss.com/audio.mp3"));
    }
}
