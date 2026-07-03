package com.poemaster.service.interaction;

import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.interaction.RepostRequest;
import com.poemaster.dto.interaction.RepostResponse;

public interface RepostService {

    RepostResponse repost(Long userId, RepostRequest request);

    void deleteRepost(Long userId, Long repostId);

    PageResult<RepostResponse> listRepostsByPost(Long postId, int page, int size);

    PageResult<RepostResponse> listMyReposts(Long userId, int page, int size);
}
