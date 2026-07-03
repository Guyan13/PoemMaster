package com.poemaster.service.feedback.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.entity.feedback.Feedback;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.feedback.FeedbackMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeedbackServiceImplTest {

    @Mock
    private FeedbackMapper feedbackMapper;

    @InjectMocks
    private FeedbackServiceImpl feedbackService;

    @Test
    void submitFeedback_success() {
        when(feedbackMapper.insert(any(Feedback.class))).thenReturn(1);

        feedbackService.submitFeedback(1L, "建议增加夜间模式");

        verify(feedbackMapper).insert(any(Feedback.class));
    }

    @Test
    void submitFeedback_emptyContent_throws() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> feedbackService.submitFeedback(1L, ""));
        assertEquals("反馈内容不能为空", ex.getMessage());
    }

    @Test
    void listMyFeedback_returnsPagedResult() {
        Page<Feedback> page = new Page<>(1, 10);
        page.setTotal(1);
        Feedback f = new Feedback();
        f.setId(1L);
        f.setContent("建议");
        page.setRecords(java.util.List.of(f));

        when(feedbackMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        var result = feedbackService.listMyFeedback(1L, 1, 10);
        assertEquals(1, result.getTotal());
    }
}
