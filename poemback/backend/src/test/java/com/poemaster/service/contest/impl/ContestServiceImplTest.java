package com.poemaster.service.contest.impl;

import com.poemaster.dto.contest.*;
import com.poemaster.entity.contest.Contest;
import com.poemaster.entity.contest.ContestAnswer;
import com.poemaster.entity.contest.ContestQuestion;
import com.poemaster.entity.contest.ContestRegistration;
import com.poemaster.entity.user.User;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.contest.ContestAnswerMapper;
import com.poemaster.mapper.contest.ContestMapper;
import com.poemaster.mapper.contest.ContestQuestionMapper;
import com.poemaster.mapper.contest.ContestRegistrationMapper;
import com.poemaster.mapper.user.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContestServiceImplTest {

    @Mock
    private ContestMapper contestMapper;
    @Mock
    private ContestRegistrationMapper registrationMapper;
    @Mock
    private ContestQuestionMapper questionMapper;
    @Mock
    private ContestAnswerMapper answerMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private ContestServiceImpl contestService;

    @Test
    void listContests_returnsList() {
        Contest contest = new Contest();
        contest.setId(1L);
        contest.setName("诗词大会");
        contest.setDeleted(0);
        when(contestMapper.selectList(any())).thenReturn(List.of(contest));

        List<ContestResponse> result = contestService.listContests(null);

        assertEquals(1, result.size());
        assertEquals("诗词大会", result.get(0).getName());
    }

    @Test
    void getContestDetail_withUserNotRegistered() {
        Contest contest = new Contest();
        contest.setId(1L);
        contest.setName("诗词大会");
        contest.setDeleted(0);
        when(contestMapper.selectById(1L)).thenReturn(contest);
        when(registrationMapper.selectOne(any())).thenReturn(null);

        ContestResponse result = contestService.getContestDetail(1L, 2L);

        assertNotNull(result);
        assertFalse(result.getIsRegistered());
    }

    @Test
    void getContestDetail_contestNotFound_throws() {
        when(contestMapper.selectById(1L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> contestService.getContestDetail(1L, null));
    }

    @Test
    void register_success_deductsPoints() {
        Contest contest = new Contest();
        contest.setId(1L);
        contest.setRegistrationStart(LocalDateTime.now().minusDays(1));
        contest.setRegistrationEnd(LocalDateTime.now().plusDays(1));
        contest.setEntryFeePoints(50);
        contest.setDeleted(0);
        when(contestMapper.selectById(1L)).thenReturn(contest);
        when(registrationMapper.selectOne(any())).thenReturn(null);

        User user = new User();
        user.setId(1L);
        user.setTotalPoints(100);
        when(userMapper.selectById(1L)).thenReturn(user);

        contestService.register(1L, 1L);

        assertEquals(50, user.getTotalPoints());
        verify(userMapper).updateById(user);
        verify(registrationMapper).insert(any(ContestRegistration.class));
    }

    @Test
    void register_freeEntry_noDeduction() {
        Contest contest = new Contest();
        contest.setId(1L);
        contest.setRegistrationStart(LocalDateTime.now().minusDays(1));
        contest.setRegistrationEnd(LocalDateTime.now().plusDays(1));
        contest.setEntryFeePoints(0);
        contest.setDeleted(0);
        when(contestMapper.selectById(1L)).thenReturn(contest);
        when(registrationMapper.selectOne(any())).thenReturn(null);
        when(userMapper.selectById(1L)).thenReturn(new User());

        contestService.register(1L, 1L);

        verify(userMapper, never()).updateById(any());
        verify(registrationMapper).insert(any(ContestRegistration.class));
    }

    @Test
    void register_insufficientPoints_throws() {
        Contest contest = new Contest();
        contest.setId(1L);
        contest.setRegistrationStart(LocalDateTime.now().minusDays(1));
        contest.setRegistrationEnd(LocalDateTime.now().plusDays(1));
        contest.setEntryFeePoints(100);
        contest.setDeleted(0);
        when(contestMapper.selectById(1L)).thenReturn(contest);
        when(registrationMapper.selectOne(any())).thenReturn(null);

        User user = new User();
        user.setId(1L);
        user.setTotalPoints(50);
        when(userMapper.selectById(1L)).thenReturn(user);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> contestService.register(1L, 1L));
        assertEquals("积分不足，无法报名", ex.getMessage());
    }

    @Test
    void register_alreadyRegistered_throws() {
        Contest contest = new Contest();
        contest.setId(1L);
        contest.setRegistrationStart(LocalDateTime.now().minusDays(1));
        contest.setRegistrationEnd(LocalDateTime.now().plusDays(1));
        contest.setDeleted(0);
        when(contestMapper.selectById(1L)).thenReturn(contest);
        when(registrationMapper.selectOne(any())).thenReturn(new ContestRegistration());

        assertThrows(BusinessException.class, () -> contestService.register(1L, 1L));
    }

    @Test
    void register_afterEnd_throws() {
        Contest contest = new Contest();
        contest.setId(1L);
        contest.setRegistrationEnd(LocalDateTime.now().minusDays(1));
        contest.setDeleted(0);
        when(contestMapper.selectById(1L)).thenReturn(contest);

        assertThrows(BusinessException.class, () -> contestService.register(1L, 1L));
    }

    @Test
    void getQuestions_success() {
        ContestRegistration reg = new ContestRegistration();
        reg.setUserId(1L);
        reg.setContestId(1L);
        when(registrationMapper.selectOne(any())).thenReturn(reg);

        ContestQuestion q = new ContestQuestion();
        q.setId(1L);
        q.setContent("题目1");
        q.setOptions("A,B,C");
        when(questionMapper.selectList(any())).thenReturn(List.of(q));

        List<ContestQuestionResponse> result = contestService.getQuestions(1L, 1L);

        assertEquals(1, result.size());
    }

    @Test
    void getQuestions_notRegistered_throws() {
        when(registrationMapper.selectOne(any())).thenReturn(null);

        assertThrows(BusinessException.class, () -> contestService.getQuestions(1L, 1L));
    }

    @Test
    void submitAnswer_correct() {
        ContestQuestion question = new ContestQuestion();
        question.setId(1L);
        question.setContestId(1L);
        question.setAnswer("A");
        question.setScore(10);
        when(questionMapper.selectById(1L)).thenReturn(question);

        ContestRegistration reg = new ContestRegistration();
        reg.setScore(0);
        when(registrationMapper.selectOne(any())).thenReturn(reg);

        ContestAnswerRequest request = new ContestAnswerRequest();
        request.setAnswer("A");
        request.setAnswerTimeMs(1000);

        Boolean result = contestService.submitAnswer(1L, 1L, 1L, request);

        assertTrue(result);
        verify(answerMapper).insert(any(ContestAnswer.class));
        verify(registrationMapper).updateById(any(ContestRegistration.class));
        verify(messagingTemplate).convertAndSend(eq("/topic/contest/1/ranking"), any(Object.class));
    }

    @Test
    void submitAnswer_incorrect() {
        ContestQuestion question = new ContestQuestion();
        question.setId(1L);
        question.setContestId(1L);
        question.setAnswer("A");
        question.setScore(10);
        when(questionMapper.selectById(1L)).thenReturn(question);

        ContestAnswerRequest request = new ContestAnswerRequest();
        request.setAnswer("B");
        request.setAnswerTimeMs(1000);

        Boolean result = contestService.submitAnswer(1L, 1L, 1L, request);

        assertFalse(result);
        verify(answerMapper).insert(any(ContestAnswer.class));
        verify(registrationMapper, never()).updateById(any(ContestRegistration.class));
    }

    @Test
    void submitAnswer_questionNotFound_throws() {
        when(questionMapper.selectById(1L)).thenReturn(null);

        ContestAnswerRequest request = new ContestAnswerRequest();
        request.setAnswer("A");

        assertThrows(BusinessException.class, () -> contestService.submitAnswer(1L, 1L, 1L, request));
    }

    @Test
    void getRanking_success() {
        ContestRegistration reg1 = new ContestRegistration();
        reg1.setUserId(1L);
        reg1.setScore(100);
        ContestRegistration reg2 = new ContestRegistration();
        reg2.setUserId(2L);
        reg2.setScore(80);
        when(registrationMapper.selectList(any())).thenReturn(List.of(reg1, reg2));

        User user1 = new User();
        user1.setId(1L);
        user1.setNickname("用户1");
        User user2 = new User();
        user2.setId(2L);
        user2.setNickname("用户2");
        when(userMapper.selectBatchIds(List.of(1L, 2L))).thenReturn(List.of(user1, user2));

        when(answerMapper.selectCount(any())).thenReturn(5L);
        when(answerMapper.selectList(any())).thenReturn(Collections.emptyList());

        List<RankingEntry> result = contestService.getRanking(1L);

        assertEquals(2, result.size());
        assertEquals(1, result.get(0).getRank());
        assertEquals("用户1", result.get(0).getNickname());
        assertEquals(100, result.get(0).getScore());
    }
}
