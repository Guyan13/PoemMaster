package com.poemaster.service.level.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.level.WrongBookResponse;
import com.poemaster.entity.level.WrongBook;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.level.WrongBookMapper;
import com.poemaster.service.level.WrongBookService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 错题本服务实现。
 */
@Service
@RequiredArgsConstructor
public class WrongBookServiceImpl implements WrongBookService {

    private final WrongBookMapper wrongBookMapper;

    @Override
    public PageResult<WrongBookResponse> listWrongBooks(Long userId, int page, int size) {
        Page<WrongBook> resultPage = wrongBookMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<WrongBook>()
                        .eq(WrongBook::getUserId, userId)
                        .orderByDesc(WrongBook::getCreatedAt));

        List<WrongBookResponse> list = resultPage.getRecords().stream()
                .map(this::convertToResponse)
                .toList();

        return PageResult.of(list, resultPage.getTotal(), page, size);
    }

    @Override
    public void addWrongBook(Long userId, Long questionId, String questionContent,
                             String correctAnswer, String userAnswer) {
        WrongBook wb = new WrongBook();
        wb.setUserId(userId);
        wb.setQuestionId(questionId);
        wb.setQuestionContent(questionContent);
        wb.setCorrectAnswer(correctAnswer);
        wb.setUserAnswer(userAnswer);
        wrongBookMapper.insert(wb);
    }

    @Override
    public void removeWrongBook(Long userId, Long wrongBookId) {
        WrongBook wb = wrongBookMapper.selectById(wrongBookId);
        if (wb == null) {
            throw new BusinessException(404, "错题记录不存在");
        }
        if (!wb.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }
        wrongBookMapper.deleteById(wrongBookId);
    }

    private WrongBookResponse convertToResponse(WrongBook wb) {
        WrongBookResponse resp = new WrongBookResponse();
        BeanUtils.copyProperties(wb, resp);
        return resp;
    }
}
