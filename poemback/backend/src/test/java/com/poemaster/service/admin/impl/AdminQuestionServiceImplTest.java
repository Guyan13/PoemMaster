package com.poemaster.service.admin.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.admin.AdminQuestionDTO;
import com.poemaster.dto.common.PageResult;
import com.poemaster.entity.level.QuestionBank;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.level.QuestionBankMapper;
import com.poemaster.service.admin.AdminQuestionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminQuestionServiceImplTest {

    @Mock
    private QuestionBankMapper questionBankMapper;

    private AdminQuestionService adminQuestionService;

    @BeforeEach
    void setUp() {
        adminQuestionService = new AdminQuestionServiceImpl(questionBankMapper);
    }

    @Test
    void listQuestions_success() {
        QuestionBank q1 = new QuestionBank();
        q1.setId(1L);
        q1.setLevel(1);
        q1.setLevelType("professional");
        q1.setQuestionType("choice");
        q1.setDeleted(0);

        Page<QuestionBank> pageResult = new Page<>(1, 20);
        pageResult.setRecords(List.of(q1));
        pageResult.setTotal(1L);
        when(questionBankMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(pageResult);

        PageResult<AdminQuestionDTO> result = adminQuestionService.listQuestions(1, 20, 1, "professional", "choice");

        assertNotNull(result);
        assertEquals(1, result.getList().size());
    }

    @Test
    void createQuestion_success() {
        AdminQuestionDTO dto = new AdminQuestionDTO();
        dto.setLevel(1);
        dto.setLevelType("professional");
        dto.setQuestionType("fill_blank");
        dto.setContent("床前明月光，____。");
        dto.setAnswer("疑是地上霜");
        dto.setScore(10);

        adminQuestionService.createQuestion(dto);

        ArgumentCaptor<QuestionBank> captor = ArgumentCaptor.forClass(QuestionBank.class);
        verify(questionBankMapper).insert(captor.capture());
        assertEquals("fill_blank", captor.getValue().getQuestionType());
    }

    @Test
    void updateQuestion_success() {
        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setDeleted(0);
        when(questionBankMapper.selectById(1L)).thenReturn(q);

        AdminQuestionDTO dto = new AdminQuestionDTO();
        dto.setContent("新内容");
        dto.setAnswer("新答案");

        adminQuestionService.updateQuestion(1L, dto);

        assertEquals("新内容", q.getContent());
        verify(questionBankMapper).updateById(q);
    }

    @Test
    void updateQuestion_notFound_throws() {
        when(questionBankMapper.selectById(1L)).thenReturn(null);
        assertThrows(BusinessException.class, () -> adminQuestionService.updateQuestion(1L, new AdminQuestionDTO()));
    }

    @Test
    void deleteQuestion_success() {
        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setDeleted(0);
        when(questionBankMapper.selectById(1L)).thenReturn(q);

        adminQuestionService.deleteQuestion(1L);

        verify(questionBankMapper).deleteById(1L);
    }

    @Test
    void deleteQuestion_notFound_throws() {
        when(questionBankMapper.selectById(1L)).thenReturn(null);
        assertThrows(BusinessException.class, () -> adminQuestionService.deleteQuestion(1L));
    }

    @Test
    void getQuestionDetail_success() {
        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setContent("题目");
        q.setDeleted(0);
        when(questionBankMapper.selectById(1L)).thenReturn(q);

        AdminQuestionDTO dto = adminQuestionService.getQuestionDetail(1L);

        assertNotNull(dto);
        assertEquals("题目", dto.getContent());
    }

    @Test
    void getQuestionDetail_notFound_throws() {
        when(questionBankMapper.selectById(1L)).thenReturn(null);
        assertThrows(BusinessException.class, () -> adminQuestionService.getQuestionDetail(1L));
    }
}
