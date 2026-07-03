package com.poemaster.service.contest.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.contest.ContestDuelResponse;
import com.poemaster.dto.contest.ContestDuelRoundResponse;
import com.poemaster.dto.contest.DuelAnswerRequest;
import com.poemaster.entity.contest.ContestDuel;
import com.poemaster.entity.contest.ContestDuelRound;
import com.poemaster.entity.contest.ContestRegistration;
import com.poemaster.entity.poetry.Poetry;
import com.poemaster.entity.user.User;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.contest.ContestDuelMapper;
import com.poemaster.mapper.contest.ContestDuelRoundMapper;
import com.poemaster.mapper.contest.ContestRegistrationMapper;
import com.poemaster.mapper.poetry.PoetryMapper;
import com.poemaster.mapper.user.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContestDuelServiceImplTest {

    @Mock
    private ContestDuelMapper duelMapper;

    @Mock
    private ContestDuelRoundMapper roundMapper;

    @Mock
    private ContestRegistrationMapper registrationMapper;

    @Mock
    private PoetryMapper poetryMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private ContestDuelServiceImpl contestDuelService;

    @Test
    void generateDuels_success_pairsByRanking() {
        ContestRegistration r1 = new ContestRegistration();
        r1.setUserId(1L);
        r1.setScore(100);
        ContestRegistration r2 = new ContestRegistration();
        r2.setUserId(2L);
        r2.setScore(90);
        ContestRegistration r3 = new ContestRegistration();
        r3.setUserId(3L);
        r3.setScore(80);
        ContestRegistration r4 = new ContestRegistration();
        r4.setUserId(4L);
        r4.setScore(70);

        when(registrationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(r1, r2, r3, r4));
        when(duelMapper.insert(any(ContestDuel.class))).thenReturn(1);

        contestDuelService.generateDuels(1L);

        verify(duelMapper, times(2)).insert(any(ContestDuel.class));
    }

    @Test
    void generateDuels_insufficientPlayers_throwsException() {
        ContestRegistration r1 = new ContestRegistration();
        r1.setUserId(1L);

        when(registrationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(r1));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> contestDuelService.generateDuels(1L));
        assertEquals("报名人数不足，无法生成对抗", ex.getMessage());
    }

    @Test
    void getMyDuel_returnsDuel() {
        ContestDuel duel = new ContestDuel();
        duel.setId(1L);
        duel.setContestId(1L);
        duel.setPlayerAId(1L);
        duel.setPlayerBId(2L);
        duel.setStatus("ongoing");
        duel.setDeleted(0);

        when(duelMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(duel);
        when(roundMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());
        when(userMapper.selectBatchIds(anyList())).thenReturn(List.of());

        ContestDuelResponse resp = contestDuelService.getMyDuel(1L, 1L);

        assertNotNull(resp);
        assertEquals(1L, resp.getDuelId());
    }

    @Test
    void getMyDuel_notFound_returnsNull() {
        when(duelMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        assertNull(contestDuelService.getMyDuel(1L, 1L));
    }

    @Test
    void startDuel_success_setsOngoingAndCreatesRound() {
        ContestDuel duel = new ContestDuel();
        duel.setId(1L);
        duel.setContestId(1L);
        duel.setStatus("pending");
        duel.setCurrentRound(0);
        duel.setTotalRounds(3);
        duel.setDeleted(0);

        when(duelMapper.selectById(1L)).thenReturn(duel);
        when(duelMapper.updateById(any(ContestDuel.class))).thenReturn(1);
        when(roundMapper.insert(any(ContestDuelRound.class))).thenReturn(1);

        contestDuelService.startDuel(1L);

        assertEquals("ongoing", duel.getStatus());
        assertEquals(1, duel.getCurrentRound());
        assertNotNull(duel.getCurrentKeyword());
        verify(roundMapper).insert(any(ContestDuelRound.class));
    }

    @Test
    void startDuel_alreadyStarted_throwsException() {
        ContestDuel duel = new ContestDuel();
        duel.setId(1L);
        duel.setStatus("ongoing");
        duel.setDeleted(0);

        when(duelMapper.selectById(1L)).thenReturn(duel);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> contestDuelService.startDuel(1L));
        assertEquals("对抗已启动或已结束", ex.getMessage());
    }

    @Test
    void submitAnswer_playerAValid_winsRound() {
        ContestDuel duel = new ContestDuel();
        duel.setId(1L);
        duel.setContestId(1L);
        duel.setPlayerAId(1L);
        duel.setPlayerBId(2L);
        duel.setStatus("ongoing");
        duel.setCurrentRound(1);
        duel.setPlayerAScore(0);
        duel.setPlayerBScore(0);
        duel.setTotalRounds(3);
        duel.setDeleted(0);

        ContestDuelRound round = new ContestDuelRound();
        round.setId(1L);
        round.setDuelId(1L);
        round.setRoundNumber(1);
        round.setKeyword("春");
        round.setPlayerBAnswer("春风又绿江南岸");
        round.setPlayerBValid(true);
        round.setPlayerBTimeMs(5000);

        DuelAnswerRequest request = new DuelAnswerRequest();
        request.setAnswer("春眠不觉晓");
        request.setTimeMs(3000);

        Poetry matched = new Poetry();
        matched.setId(1L);

        when(duelMapper.selectById(1L)).thenReturn(duel);
        when(roundMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(round);
        when(poetryMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(matched));
        when(duelMapper.updateById(any(ContestDuel.class))).thenReturn(1);
        when(roundMapper.updateById(any(ContestDuelRound.class))).thenReturn(1);

        ContestDuelRoundResponse resp = contestDuelService.submitAnswer(1L, 1L, 1, request);

        assertNotNull(resp);
        assertTrue(resp.getPlayerAValid());
        verify(roundMapper, atLeast(1)).updateById(any(ContestDuelRound.class));
    }

    @Test
    void submitAnswer_notPlayer_throwsException() {
        ContestDuel duel = new ContestDuel();
        duel.setId(1L);
        duel.setPlayerAId(1L);
        duel.setPlayerBId(2L);
        duel.setStatus("ongoing");
        duel.setCurrentRound(1);
        duel.setDeleted(0);

        DuelAnswerRequest request = new DuelAnswerRequest();
        request.setAnswer("test");

        when(duelMapper.selectById(1L)).thenReturn(duel);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> contestDuelService.submitAnswer(99L, 1L, 1, request));
        assertEquals(403, ex.getCode());
    }

    @Test
    void getDuelRounds_returnsSortedRounds() {
        ContestDuelRound r1 = new ContestDuelRound();
        r1.setId(1L);
        r1.setDuelId(1L);
        r1.setRoundNumber(1);
        r1.setKeyword("春");

        ContestDuelRound r2 = new ContestDuelRound();
        r2.setId(2L);
        r2.setDuelId(1L);
        r2.setRoundNumber(2);
        r2.setKeyword("月");

        when(roundMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(r1, r2));

        List<ContestDuelRoundResponse> list = contestDuelService.getDuelRounds(1L);

        assertEquals(2, list.size());
        assertEquals(1, list.get(0).getRoundNumber());
        assertEquals("春", list.get(0).getKeyword());
    }

    @Test
    void getDuelDetail_notFound_throwsException() {
        when(duelMapper.selectById(999L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> contestDuelService.getDuelDetail(999L));
        assertEquals("对抗不存在", ex.getMessage());
    }
}
