package com.poemaster.service.feedback;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poemaster.dto.feedback.FeedbackResponse;

public interface FeedbackService {

    void submitFeedback(Long userId, String content);

    IPage<FeedbackResponse> listMyFeedback(Long userId, long page, long size);

    FeedbackResponse getFeedbackDetail(Long userId, Long feedbackId);
}
