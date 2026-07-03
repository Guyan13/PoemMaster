package com.poemaster.service.contest.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.contest.FinalAnswerRequest;
import com.poemaster.dto.contest.FinalCreationRequest;
import com.poemaster.dto.contest.RankingEntry;
import com.poemaster.dto.poetry.AiReviewResult;
import com.poemaster.entity.contest.*;
import com.poemaster.entity.user.User;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.contest.*;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.poetry.AiReviewService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContestFinalServiceImplTest {

    @Mock
    private ContestFinalMapper finalMapper;

    @Mock
    private ContestFinalParticipantMapper participantMapper;

    @Mock
    private ContestFinalRoundMapper roundMapper;

    @Mock
    private ContestFinalAnswerMapper answerMapper;

    @Mock
    private ContestFinalCreationMapper creationMapper;

    @Mock
    private ContestDuelMapper duelMapper;

    @Mock
    private ContestQuestionMapper questionMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Mock
    private AiReviewService aiReviewService;

    @InjectMocks
    private ContestFinalServiceImpl contestFinalService;

    @Test
    void generateFinal_success_fromDuelWinners() {
        ContestDuel d1 = new ContestDuel();
        d1.setContestId(1L);
        d1.setWinnerId(10L);
        d1.setStatus("completed");
        d1.setDeleted(0);

        ContestDuel d2 = new ContestDuel();
        d2.setContestId(1L);
        d2.setWinnerId(20L);
        d2.setStatus("completed");
        d2.setDeleted(0);

        when(duelMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(d1, d2));
        when(finalMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(finalMapper.insert(any(ContestFinal.class))).thenAnswer(inv -> {
            ContestFinal f = inv.getArgument(0);
            f.setId(100L);
            return 1;
        });
        when(participantMapper.insert(any(ContestFinalParticipant.class))).thenReturn(1);

        contestFinalService.generateFinal(1L);

        verify(finalMapper).insert(any(ContestFinal.class));
        verify(participantMapper, times(2)).insert(any(ContestFinalParticipant.class));
    }

    @Test
    void generateFinal_noWinners_throwsException() {
        when(duelMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        BusinessException ex = assertThrows(BusinessException.class,
                () -> contestFinalService.generateFinal(1L));
        assertEquals("暂无半决赛胜者，无法生成总决赛", ex.getMessage());
    }

    @Test
    void getMyFinal_returnsFinal() {
        ContestFinal contestFinal = new ContestFinal();
        contestFinal.setId(100L);
        contestFinal.setContestId(1L);
        contestFinal.setStatus("pending");
        contestFinal.setDeleted(0);

        when(finalMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(contestFinal);
        when(participantMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());
        when(roundMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());
        when(userMapper.selectBatchIds(anyList())).thenReturn(List.of());

        var resp = contestFinalService.getMyFinal(10L, 1L);

        assertNotNull(resp);
        assertEquals(100L, resp.getFinalId());
    }

    @Test
    void startFinal_success_createsRounds() {
        ContestFinal contestFinal = new ContestFinal();
        contestFinal.setId(100L);
        contestFinal.setContestId(1L);
        contestFinal.setStatus("pending");
        contestFinal.setCurrentRound(0);
        contestFinal.setTotalRounds(5);
        contestFinal.setDeleted(0);

        List<ContestQuestion> questions = new ArrayList<>(List.of(
                createQuestion(1L), createQuestion(2L), createQuestion(3L),
                createQuestion(4L), createQuestion(5L), createQuestion(6L)
        ));

        when(finalMapper.selectById(100L)).thenReturn(contestFinal);
        when(questionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(questions);
        when(roundMapper.insert(any(ContestFinalRound.class))).thenReturn(1);
        when(finalMapper.updateById(any(ContestFinal.class))).thenReturn(1);

        contestFinalService.startFinal(100L);

        assertEquals("ongoing", contestFinal.getStatus());
        assertEquals(1, contestFinal.getCurrentRound());
        verify(roundMapper, times(5)).insert(any(ContestFinalRound.class));
    }

    @Test
    void startFinal_insufficientQuestions_throwsException() {
        ContestFinal contestFinal = new ContestFinal();
        contestFinal.setId(100L);
        contestFinal.setContestId(1L);
        contestFinal.setStatus("pending");
        contestFinal.setDeleted(0);

        when(finalMapper.selectById(100L)).thenReturn(contestFinal);
        when(questionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        BusinessException ex = assertThrows(BusinessException.class,
                () -> contestFinalService.startFinal(100L));
        assertEquals("题库题目不足，无法启动总决赛", ex.getMessage());
    }

    @Test
    void submitAnswer_correct_scoresPoints() {
        ContestFinal contestFinal = new ContestFinal();
        contestFinal.setId(100L);
        contestFinal.setContestId(1L);
        contestFinal.setStatus("ongoing");
        contestFinal.setCurrentRound(1);
        contestFinal.setTotalRounds(5);
        contestFinal.setDeleted(0);

        ContestFinalRound round = new ContestFinalRound();
        round.setId(10L);
        round.setFinalId(100L);
        round.setRoundNumber(1);
        round.setQuestionId(1L);
        round.setStatus("ongoing");

        ContestQuestion question = new ContestQuestion();
        question.setId(1L);
        question.setAnswer("A");

        ContestFinalParticipant p = new ContestFinalParticipant();
        p.setFinalId(100L);
        p.setUserId(10L);
        p.setQuizScore(0);
        p.setCreationScore(0);

        FinalAnswerRequest request = new FinalAnswerRequest();
        request.setAnswer("A");
        request.setTimeMs(2000);

        when(finalMapper.selectById(100L)).thenReturn(contestFinal);
        when(roundMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(round);
        when(questionMapper.selectById(1L)).thenReturn(question);
        when(participantMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(p);
        when(answerMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(answerMapper.insert(any(ContestFinalAnswer.class))).thenAnswer(inv -> {
            ContestFinalAnswer a = inv.getArgument(0);
            a.setId(1L);
            return 1;
        });
        when(participantMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(p));
        when(answerMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);
        when(answerMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());
        when(roundMapper.updateById(any(ContestFinalRound.class))).thenReturn(1);
        when(finalMapper.updateById(any(ContestFinal.class))).thenReturn(1);

        ContestFinalAnswer answer = contestFinalService.submitAnswer(10L, 100L, 1, request);

        assertNotNull(answer);
        assertTrue(answer.getIsCorrect());
    }

    @Test
    void submitAnswer_alreadySubmitted_throwsException() {
        ContestFinal contestFinal = new ContestFinal();
        contestFinal.setId(100L);
        contestFinal.setStatus("ongoing");
        contestFinal.setCurrentRound(1);
        contestFinal.setDeleted(0);

        ContestFinalRound round = new ContestFinalRound();
        round.setId(10L);
        round.setFinalId(100L);
        round.setRoundNumber(1);
        round.setStatus("ongoing");

        ContestFinalParticipant p = new ContestFinalParticipant();
        p.setFinalId(100L);
        p.setUserId(10L);

        ContestFinalAnswer exist = new ContestFinalAnswer();
        exist.setRoundId(10L);
        exist.setUserId(10L);

        FinalAnswerRequest request = new FinalAnswerRequest();
        request.setAnswer("A");

        when(finalMapper.selectById(100L)).thenReturn(contestFinal);
        when(roundMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(round);
        when(participantMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(p);
        when(answerMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(exist);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> contestFinalService.submitAnswer(10L, 100L, 1, request));
        assertEquals("已提交过答案", ex.getMessage());
    }

    @Test
    void submitCreation_success_aiScores() {
        ContestFinal contestFinal = new ContestFinal();
        contestFinal.setId(100L);
        contestFinal.setStatus("ongoing");
        contestFinal.setDeleted(0);

        ContestFinalParticipant p = new ContestFinalParticipant();
        p.setFinalId(100L);
        p.setUserId(10L);
        p.setQuizScore(20);
        p.setCreationScore(0);

        FinalCreationRequest request = new FinalCreationRequest();
        request.setTheme("春天");
        request.setContent("春风又绿江南岸");

        AiReviewResult result = new AiReviewResult();
        result.setTotal(88);
        result.setOverall("意境优美");

        when(finalMapper.selectById(100L)).thenReturn(contestFinal);
        when(participantMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(p);
        when(creationMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(aiReviewService.review("春天", "春风又绿江南岸")).thenReturn(result);
        when(creationMapper.insert(any(ContestFinalCreation.class))).thenReturn(1);
        when(participantMapper.updateById(any(ContestFinalParticipant.class))).thenReturn(1);

        contestFinalService.submitCreation(10L, 100L, request);

        verify(creationMapper).insert(any(ContestFinalCreation.class));
        verify(participantMapper).updateById(any(ContestFinalParticipant.class));
    }

    @Test
    void completeFinal_calculatesRanking() {
        ContestFinal contestFinal = new ContestFinal();
        contestFinal.setId(100L);
        contestFinal.setStatus("ongoing");
        contestFinal.setDeleted(0);

        ContestFinalParticipant p1 = new ContestFinalParticipant();
        p1.setUserId(1L);
        p1.setQuizScore(50);
        p1.setCreationScore(80);
        p1.setTotalScore(130);

        ContestFinalParticipant p2 = new ContestFinalParticipant();
        p2.setUserId(2L);
        p2.setQuizScore(40);
        p2.setCreationScore(70);
        p2.setTotalScore(110);

        when(finalMapper.selectById(100L)).thenReturn(contestFinal);
        when(participantMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(p1, p2));
        when(participantMapper.updateById(any(ContestFinalParticipant.class))).thenReturn(1);
        when(finalMapper.updateById(any(ContestFinal.class))).thenReturn(1);

        contestFinalService.completeFinal(100L);

        assertEquals("completed", contestFinal.getStatus());
        assertEquals(1, p1.getRankNumber());
        assertEquals(2, p2.getRankNumber());
    }

    @Test
    void getRanking_returnsSortedList() {
        ContestFinalParticipant p1 = new ContestFinalParticipant();
        p1.setUserId(1L);
        p1.setTotalScore(100);

        ContestFinalParticipant p2 = new ContestFinalParticipant();
        p2.setUserId(2L);
        p2.setTotalScore(80);

        User u1 = new User();
        u1.setId(1L);
        u1.setNickname("用户A");

        User u2 = new User();
        u2.setId(2L);
        u2.setNickname("用户B");

        when(participantMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(p1, p2));
        when(userMapper.selectBatchIds(anyList())).thenReturn(List.of(u1, u2));

        List<RankingEntry> ranking = contestFinalService.getRanking(100L);

        assertEquals(2, ranking.size());
        assertEquals(1L, ranking.get(0).getUserId());
        assertEquals(1, ranking.get(0).getRank());
    }

    private ContestQuestion createQuestion(Long id) {
        ContestQuestion q = new ContestQuestion();
        q.setId(id);
        q.setContestId(1L);
        q.setContent("题目" + id);
        q.setAnswer("A");
        q.setScore(10);
        return q;
    }
}
