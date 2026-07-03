package com.poemaster.service.admin.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.admin.AdminQuestionDTO;
import com.poemaster.dto.common.PageResult;
import com.poemaster.entity.level.QuestionBank;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.level.QuestionBankMapper;
import com.poemaster.service.admin.AdminQuestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理后台 — 题库管理服务实现。
 * 直接依赖 QuestionBankMapper，利用 @TableLogic 实现软删除。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminQuestionServiceImpl implements AdminQuestionService {

    private final QuestionBankMapper questionBankMapper;

    @Override
    public PageResult<AdminQuestionDTO> listQuestions(int page, int size, Integer level, String levelType, String questionType) {
        LambdaQueryWrapper<QuestionBank> wrapper = new LambdaQueryWrapper<QuestionBank>()
                .eq(QuestionBank::getDeleted, 0)
                .orderByDesc(QuestionBank::getCreatedAt);
        if (level != null) {
            wrapper.eq(QuestionBank::getLevel, level);
        }
        if (levelType != null && !levelType.isBlank()) {
            wrapper.eq(QuestionBank::getLevelType, levelType);
        }
        if (questionType != null && !questionType.isBlank()) {
            wrapper.eq(QuestionBank::getQuestionType, questionType);
        }
        Page<QuestionBank> result = questionBankMapper.selectPage(new Page<>(page, size), wrapper);
        List<AdminQuestionDTO> list = result.getRecords().stream()
                .map(this::convertToDTO)
                .toList();
        return PageResult.of(list, result.getTotal(), page, size);
    }

    @Override
    public void createQuestion(AdminQuestionDTO dto) {
        QuestionBank q = new QuestionBank();
        q.setLevel(dto.getLevel());
        q.setLevelType(dto.getLevelType());
        q.setQuestionType(dto.getQuestionType());
        q.setCategory(dto.getCategory());
        q.setContent(dto.getContent());
        q.setOptions(dto.getOptions());
        q.setAnswer(dto.getAnswer());
        q.setScore(dto.getScore() != null ? dto.getScore() : 10);
        questionBankMapper.insert(q);
        log.info("管理员新增题目: questionId={}", q.getId());
    }

    @Override
    public void updateQuestion(Long id, AdminQuestionDTO dto) {
        QuestionBank q = questionBankMapper.selectById(id);
        if (q == null || q.getDeleted() != 0) {
            throw new BusinessException("题目不存在");
        }
        q.setLevel(dto.getLevel());
        q.setLevelType(dto.getLevelType());
        q.setQuestionType(dto.getQuestionType());
        q.setCategory(dto.getCategory());
        q.setContent(dto.getContent());
        q.setOptions(dto.getOptions());
        q.setAnswer(dto.getAnswer());
        q.setScore(dto.getScore());
        questionBankMapper.updateById(q);
        log.info("管理员更新题目: questionId={}", id);
    }

    @Override
    public void deleteQuestion(Long id) {
        QuestionBank q = questionBankMapper.selectById(id);
        if (q == null || q.getDeleted() != 0) {
            throw new BusinessException("题目不存在");
        }
        questionBankMapper.deleteById(id);
        log.info("管理员删除题目: questionId={}", id);
    }

    @Override
    public AdminQuestionDTO getQuestionDetail(Long id) {
        QuestionBank q = questionBankMapper.selectById(id);
        if (q == null || q.getDeleted() != 0) {
            throw new BusinessException("题目不存在");
        }
        return convertToDTO(q);
    }

    private AdminQuestionDTO convertToDTO(QuestionBank q) {
        AdminQuestionDTO dto = new AdminQuestionDTO();
        dto.setId(q.getId());
        dto.setLevel(q.getLevel());
        dto.setLevelType(q.getLevelType());
        dto.setQuestionType(q.getQuestionType());
        dto.setCategory(q.getCategory());
        dto.setContent(q.getContent());
        dto.setOptions(q.getOptions());
        dto.setAnswer(q.getAnswer());
        dto.setScore(q.getScore());
        dto.setCreatedAt(q.getCreatedAt());
        return dto;
    }
}
