package com.poemaster.service.feedback.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.feedback.FeedbackResponse;
import com.poemaster.entity.feedback.Feedback;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.feedback.FeedbackMapper;
import com.poemaster.service.feedback.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackMapper feedbackMapper;

    @Override
    public void submitFeedback(Long userId, String content) {
        if (content == null || content.isBlank()) {
            throw new BusinessException("反馈内容不能为空");
        }
        Feedback feedback = new Feedback();
        feedback.setUserId(userId);
        feedback.setContent(content.trim());
        feedback.setStatus("submitted");
        feedbackMapper.insert(feedback);
    }

    @Override
    public IPage<FeedbackResponse> listMyFeedback(Long userId, long page, long size) {
        Page<Feedback> pageParam = new Page<>(page, size);
        return feedbackMapper.selectPage(pageParam,
                        new LambdaQueryWrapper<Feedback>()
                                .eq(Feedback::getUserId, userId)
                                .orderByDesc(Feedback::getCreatedAt))
                .convert(this::convert);
    }

    @Override
    public FeedbackResponse getFeedbackDetail(Long userId, Long feedbackId) {
        Feedback feedback = feedbackMapper.selectById(feedbackId);
        if (feedback == null) {
            throw new BusinessException(404, "反馈记录不存在");
        }
        if (!feedback.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权查看");
        }
        return convert(feedback);
    }

    private FeedbackResponse convert(Feedback f) {
        FeedbackResponse r = new FeedbackResponse();
        r.setId(f.getId());
        r.setContent(f.getContent());
        r.setStatus(f.getStatus());
        r.setReply(f.getReply());
        r.setCreatedAt(f.getCreatedAt());
        r.setUpdatedAt(f.getUpdatedAt());
        return r;
    }
}
