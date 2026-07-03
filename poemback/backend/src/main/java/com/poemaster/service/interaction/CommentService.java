package com.poemaster.service.interaction;

import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.interaction.CommentRequest;
import com.poemaster.dto.interaction.CommentResponse;

public interface CommentService {

    PageResult<CommentResponse> listComments(Long postId, int page, int size);

    PageResult<CommentResponse> listComments(String targetType, Long targetId, int page, int size);

    CommentResponse addComment(Long userId, Long postId, CommentRequest request);

    CommentResponse addComment(Long userId, Long targetId, String targetType, CommentRequest request);

    void deleteComment(Long userId, Long commentId);
}
