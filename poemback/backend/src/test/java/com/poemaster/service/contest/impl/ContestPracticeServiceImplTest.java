package com.poemaster.service.contest.impl;

import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.contest.*;
import com.poemaster.entity.contest.ContestPractice;
import com.poemaster.entity.contest.ContestQuestion;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.contest.ContestPracticeMapper;
import com.poemaster.mapper.contest.ContestQuestionMapper;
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
class ContestPracticeServiceImplTest {

    @Mock
    private ContestPracticeMapper contestPracticeMapper;

    @Mock
    private ContestQuestionMapper contestQuestionMapper;

    @InjectMocks
    private ContestPracticeServiceImpl contestPracticeService;

    @Test
    void startPractice_returnsResponse() {
        ContestQuestion q = new ContestQuestion();
        q.setId(1L);
        q.setContent("题目1");
        q.setAnswer("A");
        q.setScore(10);
        q.setDeleted(0);

        when(contestQuestionMapper.selectList(any())).thenReturn(new java.util.ArrayList<>(List.of(q)));
        when(contestPracticeMapper.insert(any(ContestPractice.class))).thenAnswer(inv -> {
            ContestPractice p = inv.getArgument(0);
            p.setId(100L);
            return 1;
        });

        PracticeStartResponse response = contestPracticeService.startPractice(1L, 1L);

        assertNotNull(response);
        assertEquals(100L, response.getPracticeId());
        assertNotNull(response.getQuestions());
    }

    @Test
    void submitAnswer_correct_updatesScore() {
        ContestPractice practice = new ContestPractice();
        practice.setId(1L);
        practice.setUserId(1L);
        practice.setStatus("in_progress");
        practice.setCorrectCount(0);
        practice.setScore(0);
        practice.setDeleted(0);

        ContestQuestion question = new ContestQuestion();
        question.setId(1L);
        question.setAnswer("A");
        question.setScore(10);

        when(contestPracticeMapper.selectById(1L)).thenReturn(practice);
        when(contestQuestionMapper.selectById(1L)).thenReturn(question);

        PracticeSubmitRequest request = new PracticeSubmitRequest();
        request.setPracticeId(1L);
        request.setQuestionId(1L);
        request.setAnswer("A");

        Boolean result = contestPracticeService.submitAnswer(1L, request);

        assertTrue(result);
        verify(contestPracticeMapper).updateById(any(ContestPractice.class));
    }

    @Test
    void finishPractice_returnsResult() {
        ContestPractice practice = new ContestPractice();
        practice.setId(1L);
        practice.setUserId(1L);
        practice.setStatus("in_progress");
        practice.setTotalQuestions(5);
        practice.setCorrectCount(3);
        practice.setScore(30);
        practice.setDeleted(0);

        when(contestPracticeMapper.selectById(1L)).thenReturn(practice);

        PracticeResultResponse response = contestPracticeService.finishPractice(1L, 1L);

        assertNotNull(response);
        assertEquals(3, response.getCorrectCount());
        assertEquals(30, response.getScore());
        verify(contestPracticeMapper).updateById(any(ContestPractice.class));
    }

    @Test
    void getResult_returnsResult() {
        ContestPractice practice = new ContestPractice();
        practice.setId(1L);
        practice.setUserId(1L);
        practice.setStatus("finished");
        practice.setTotalQuestions(5);
        practice.setCorrectCount(2);
        practice.setScore(20);
        practice.setDeleted(0);

        when(contestPracticeMapper.selectById(1L)).thenReturn(practice);

        PracticeResultResponse response = contestPracticeService.getResult(1L, 1L);

        assertNotNull(response);
        assertEquals(2, response.getCorrectCount());
    }

    @Test
    void getHistory_returnsPageResult() {
        when(contestPracticeMapper.selectPage(any(), any()))
                .thenReturn(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 20, 0));

        PageResult<PracticeResultResponse> result = contestPracticeService.getHistory(1L, 1, 20);

        assertNotNull(result);
        assertNotNull(result.getList());
    }
}
