package com.poemaster.service.level.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.level.ReviewListResponse;
import com.poemaster.entity.level.ReviewList;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.level.ReviewListMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewListServiceImplTest {

    @Mock
    private ReviewListMapper reviewListMapper;

    @InjectMocks
    private ReviewListServiceImpl reviewListService;

    @Test
    void listReviews_success() {
        ReviewList review = new ReviewList();
        review.setId(1L);
        review.setUserId(1L);
        review.setQuestionId(10L);
        review.setNote("重点复习");

        Page<ReviewList> page = new Page<>(1, 10);
        page.setRecords(List.of(review));
        page.setTotal(1);

        when(reviewListMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(page);

        PageResult<ReviewListResponse> result = reviewListService.listReviews(1L, 1, 10);

        assertEquals(1, result.getTotal());
        assertEquals("重点复习", result.getList().get(0).getNote());
    }

    @Test
    void addReview_success() {
        when(reviewListMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        reviewListService.addReview(1L, 10L, "重点复习");

        verify(reviewListMapper).insert(any(ReviewList.class));
    }

    @Test
    void addReview_duplicate_throws409() {
        when(reviewListMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(new ReviewList());

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reviewListService.addReview(1L, 10L, "重点复习"));
        assertEquals(409, ex.getCode());
    }

    @Test
    void removeReview_success() {
        ReviewList review = new ReviewList();
        review.setId(1L);
        review.setUserId(1L);

        when(reviewListMapper.selectById(1L)).thenReturn(review);

        reviewListService.removeReview(1L, 1L);

        verify(reviewListMapper).deleteById(1L);
    }

    @Test
    void removeReview_notOwner_throws403() {
        ReviewList review = new ReviewList();
        review.setId(1L);
        review.setUserId(2L);

        when(reviewListMapper.selectById(1L)).thenReturn(review);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reviewListService.removeReview(1L, 1L));
        assertEquals(403, ex.getCode());
    }
}
