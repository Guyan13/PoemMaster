package com.poemaster.service.level.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.level.ReviewListResponse;
import com.poemaster.entity.level.ReviewList;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.level.ReviewListMapper;
import com.poemaster.service.level.ReviewListService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 复习清单服务实现。
 */
@Service
@RequiredArgsConstructor
public class ReviewListServiceImpl implements ReviewListService {

    private final ReviewListMapper reviewListMapper;

    @Override
    public PageResult<ReviewListResponse> listReviews(Long userId, int page, int size) {
        Page<ReviewList> resultPage = reviewListMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<ReviewList>()
                        .eq(ReviewList::getUserId, userId)
                        .orderByDesc(ReviewList::getCreatedAt));

        List<ReviewListResponse> list = resultPage.getRecords().stream()
                .map(this::convertToResponse)
                .toList();

        return PageResult.of(list, resultPage.getTotal(), page, size);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addReview(Long userId, Long questionId, String note) {
        ReviewList exist = reviewListMapper.selectOne(
                new LambdaQueryWrapper<ReviewList>()
                        .eq(ReviewList::getUserId, userId)
                        .eq(ReviewList::getQuestionId, questionId));
        if (exist != null) {
            throw new BusinessException(409, "该题目已在复习清单中");
        }

        ReviewList review = new ReviewList();
        review.setUserId(userId);
        review.setQuestionId(questionId);
        review.setNote(note);
        reviewListMapper.insert(review);
    }

    @Override
    public void removeReview(Long userId, Long reviewId) {
        ReviewList review = reviewListMapper.selectById(reviewId);
        if (review == null) {
            throw new BusinessException(404, "复习记录不存在");
        }
        if (!review.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }
        reviewListMapper.deleteById(reviewId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeReviewByQuestionId(Long userId, Long questionId) {
        ReviewList review = reviewListMapper.selectOne(
                new LambdaQueryWrapper<ReviewList>()
                        .eq(ReviewList::getUserId, userId)
                        .eq(ReviewList::getQuestionId, questionId));
        if (review == null) {
            throw new BusinessException(404, "复习记录不存在");
        }
        reviewListMapper.deleteById(review.getId());
    }

    private ReviewListResponse convertToResponse(ReviewList review) {
        ReviewListResponse resp = new ReviewListResponse();
        BeanUtils.copyProperties(review, resp);
        return resp;
    }
}
