package com.poemaster.service.level;

import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.level.ReviewListResponse;

public interface ReviewListService {

    PageResult<ReviewListResponse> listReviews(Long userId, int page, int size);

    void addReview(Long userId, Long questionId, String note);

    void removeReview(Long userId, Long reviewId);

    void removeReviewByQuestionId(Long userId, Long questionId);
}
