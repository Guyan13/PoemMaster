package com.poemaster.service.interaction;

import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.interaction.PostRequest;
import com.poemaster.dto.interaction.PostResponse;

public interface PostService {

    PageResult<PostResponse> listPosts(String sortBy, int page, int size);

    PostResponse getPostDetail(Long postId);

    PostResponse createPost(Long userId, PostRequest request);

    PostResponse updatePost(Long userId, Long postId, PostRequest request);

    void deletePost(Long userId, Long postId);

    PageResult<PostResponse> getMyPosts(Long userId, int page, int size);
}
