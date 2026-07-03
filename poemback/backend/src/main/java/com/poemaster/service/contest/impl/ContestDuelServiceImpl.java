package com.poemaster.service.contest.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.contest.ContestDuelResponse;
import com.poemaster.dto.contest.ContestDuelRoundResponse;
import com.poemaster.dto.contest.DuelAnswerRequest;
import com.poemaster.dto.contest.DuelStatusMessage;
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
import com.poemaster.service.contest.ContestDuelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContestDuelServiceImpl implements ContestDuelService {

    private static final List<String> KEYWORDS = List.of(
            "花", "月", "春", "风", "山", "水", "人", "天", "云", "雨",
            "雪", "江", "海", "日", "夜", "酒", "梦", "情", "秋", "归"
    );
    private static final Random RANDOM = new Random();
    private static final int TOTAL_ROUNDS = 3;
    private static final int ROUND_SCORE = 10;

    private final ContestDuelMapper duelMapper;
    private final ContestDuelRoundMapper roundMapper;
    private final ContestRegistrationMapper registrationMapper;
    private final PoetryMapper poetryMapper;
    private final UserMapper userMapper;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateDuels(Long contestId) {
        List<ContestRegistration> regs = registrationMapper.selectList(
                new LambdaQueryWrapper<ContestRegistration>()
                        .eq(ContestRegistration::getContestId, contestId)
                        .eq(ContestRegistration::getDeleted, 0)
                        .orderByDesc(ContestRegistration::getScore));

        if (regs.size() < 2) {
            throw new BusinessException("报名人数不足，无法生成对抗");
        }

        // 取前 N 名（偶数个），两两匹配
        int count = regs.size() % 2 == 0 ? regs.size() : regs.size() - 1;
        for (int i = 0; i < count; i += 2) {
            ContestDuel duel = new ContestDuel();
            duel.setContestId(contestId);
            duel.setPlayerAId(regs.get(i).getUserId());
            duel.setPlayerBId(regs.get(i + 1).getUserId());
            duel.setStatus("pending");
            duel.setPlayerAScore(0);
            duel.setPlayerBScore(0);
            duel.setCurrentRound(0);
            duel.setTotalRounds(TOTAL_ROUNDS);
            duelMapper.insert(duel);
        }
    }

    @Override
    public ContestDuelResponse getMyDuel(Long userId, Long contestId) {
        ContestDuel duel = duelMapper.selectOne(
                new LambdaQueryWrapper<ContestDuel>()
                        .eq(ContestDuel::getContestId, contestId)
                        .and(w -> w.eq(ContestDuel::getPlayerAId, userId)
                                .or()
                                .eq(ContestDuel::getPlayerBId, userId))
                        .eq(ContestDuel::getDeleted, 0)
                        .orderByDesc(ContestDuel::getCreatedAt)
                        .last("LIMIT 1"));
        if (duel == null) {
            return null;
        }
        return convertToResponse(duel, true);
    }

    @Override
    public ContestDuelResponse getDuelDetail(Long duelId) {
        ContestDuel duel = duelMapper.selectById(duelId);
        if (duel == null || duel.getDeleted() == 1) {
            throw new BusinessException("对抗不存在");
        }
        return convertToResponse(duel, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startDuel(Long duelId) {
        ContestDuel duel = duelMapper.selectById(duelId);
        if (duel == null || duel.getDeleted() == 1) {
            throw new BusinessException("对抗不存在");
        }
        if (!"pending".equals(duel.getStatus())) {
            throw new BusinessException("对抗已启动或已结束");
        }

        duel.setStatus("ongoing");
        duel.setCurrentRound(1);
        duel.setCurrentKeyword(randomKeyword());
        duel.setStartedAt(LocalDateTime.now());
        duelMapper.updateById(duel);

        // 创建第一回合记录
        createRound(duelId, 1, duel.getCurrentKeyword());

        broadcastDuelStatus(duel);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ContestDuelRoundResponse submitAnswer(Long userId, Long duelId,
                                                  Integer roundNumber,
                                                  DuelAnswerRequest request) {
        ContestDuel duel = duelMapper.selectById(duelId);
        ContestDuelRound round = validateAndGetRound(duel, duelId, roundNumber, userId);

        boolean isPlayerA = duel.getPlayerAId().equals(userId);
        boolean valid = judgeAnswer(round.getKeyword(), request.getAnswer());
        updatePlayerAnswer(round, isPlayerA, request.getAnswer(), valid, request.getTimeMs());
        roundMapper.updateById(round);

        if (round.getPlayerAAnswer() != null && round.getPlayerBAnswer() != null) {
            settleRound(duel, round);
        }

        broadcastDuelStatus(duel);
        return convertRoundToResponse(round);
    }

    private ContestDuelRound validateAndGetRound(ContestDuel duel, Long duelId,
                                                  Integer roundNumber, Long userId) {
        if (duel == null || duel.getDeleted() == 1) {
            throw new BusinessException("对抗不存在");
        }
        if (!"ongoing".equals(duel.getStatus())) {
            throw new BusinessException("对抗未在进行中");
        }
        if (!duel.getCurrentRound().equals(roundNumber)) {
            throw new BusinessException("回合号不匹配");
        }
        boolean isPlayerA = duel.getPlayerAId().equals(userId);
        boolean isPlayerB = duel.getPlayerBId().equals(userId);
        if (!isPlayerA && !isPlayerB) {
            throw new BusinessException(403, "非本场对抗选手");
        }

        ContestDuelRound round = roundMapper.selectOne(
                new LambdaQueryWrapper<ContestDuelRound>()
                        .eq(ContestDuelRound::getDuelId, duelId)
                        .eq(ContestDuelRound::getRoundNumber, roundNumber)
                        .eq(ContestDuelRound::getDeleted, 0));
        if (round == null) {
            throw new BusinessException("回合不存在");
        }
        return round;
    }

    private void updatePlayerAnswer(ContestDuelRound round, boolean isPlayerA,
                                     String answer, boolean valid, Integer timeMs) {
        if (isPlayerA) {
            if (round.getPlayerAAnswer() != null) {
                throw new BusinessException("已提交过答案");
            }
            round.setPlayerAAnswer(answer);
            round.setPlayerAValid(valid);
            round.setPlayerATimeMs(timeMs);
        } else {
            if (round.getPlayerBAnswer() != null) {
                throw new BusinessException("已提交过答案");
            }
            round.setPlayerBAnswer(answer);
            round.setPlayerBValid(valid);
            round.setPlayerBTimeMs(timeMs);
        }
    }

    @Override
    public List<ContestDuelRoundResponse> getDuelRounds(Long duelId) {
        List<ContestDuelRound> rounds = roundMapper.selectList(
                new LambdaQueryWrapper<ContestDuelRound>()
                        .eq(ContestDuelRound::getDuelId, duelId)
                        .eq(ContestDuelRound::getDeleted, 0)
                        .orderByAsc(ContestDuelRound::getRoundNumber));
        return rounds.stream()
                .map(this::convertRoundToResponse)
                .toList();
    }

    private void createRound(Long duelId, int roundNumber, String keyword) {
        ContestDuelRound round = new ContestDuelRound();
        round.setDuelId(duelId);
        round.setRoundNumber(roundNumber);
        round.setKeyword(keyword);
        roundMapper.insert(round);
    }

    private boolean judgeAnswer(String keyword, String answer) {
        if (answer == null || !answer.contains(keyword)) {
            return false;
        }
        // 本地诗词库匹配（P0 精确 / P1 AI 兜底）
        List<Poetry> exact = poetryMapper.selectList(
                new LambdaQueryWrapper<Poetry>()
                        .like(Poetry::getContent, answer)
                        .eq(Poetry::getDeleted, 0)
                        .last("LIMIT 1"));
        if (!exact.isEmpty()) {
            return true;
        }
        List<Poetry> titleMatch = poetryMapper.selectList(
                new LambdaQueryWrapper<Poetry>()
                        .like(Poetry::getTitle, answer)
                        .eq(Poetry::getDeleted, 0)
                        .last("LIMIT 1"));
        return !titleMatch.isEmpty();
    }

    private void settleRound(ContestDuel duel, ContestDuelRound round) {
        Long roundWinner = determineRoundWinner(duel, round);
        round.setRoundWinnerId(roundWinner);
        roundMapper.updateById(round);

        proceedToNextState(duel);
        duelMapper.updateById(duel);
    }

    private Long determineRoundWinner(ContestDuel duel, ContestDuelRound round) {
        boolean aValid = Boolean.TRUE.equals(round.getPlayerAValid());
        boolean bValid = Boolean.TRUE.equals(round.getPlayerBValid());

        if (aValid && !bValid) {
            duel.setPlayerAScore(duel.getPlayerAScore() + ROUND_SCORE);
            return duel.getPlayerAId();
        }
        if (!aValid && bValid) {
            duel.setPlayerBScore(duel.getPlayerBScore() + ROUND_SCORE);
            return duel.getPlayerBId();
        }
        if (aValid && bValid) {
            return resolveSpeedWinner(duel, round);
        }
        return null;
    }

    private Long resolveSpeedWinner(ContestDuel duel, ContestDuelRound round) {
        int aTime = round.getPlayerATimeMs() != null ? round.getPlayerATimeMs() : Integer.MAX_VALUE;
        int bTime = round.getPlayerBTimeMs() != null ? round.getPlayerBTimeMs() : Integer.MAX_VALUE;
        if (aTime < bTime) {
            duel.setPlayerAScore(duel.getPlayerAScore() + ROUND_SCORE);
            return duel.getPlayerAId();
        }
        if (bTime < aTime) {
            duel.setPlayerBScore(duel.getPlayerBScore() + ROUND_SCORE);
            return duel.getPlayerBId();
        }
        return null;
    }

    private void proceedToNextState(ContestDuel duel) {
        if (duel.getCurrentRound() >= duel.getTotalRounds()) {
            finishDuel(duel);
            return;
        }
        int nextRound = duel.getCurrentRound() + 1;
        duel.setCurrentRound(nextRound);
        duel.setCurrentKeyword(randomKeyword());
        duelMapper.updateById(duel);
        createRound(duel.getId(), nextRound, duel.getCurrentKeyword());
    }

    private void finishDuel(ContestDuel duel) {
        duel.setStatus("completed");
        duel.setEndedAt(LocalDateTime.now());

        if (duel.getPlayerAScore() > duel.getPlayerBScore()) {
            duel.setWinnerId(duel.getPlayerAId());
        } else if (duel.getPlayerBScore() > duel.getPlayerAScore()) {
            duel.setWinnerId(duel.getPlayerBId());
        }
        // 同分则 winner 为 null（平局）

        duelMapper.updateById(duel);
    }

    private String randomKeyword() {
        return KEYWORDS.get(RANDOM.nextInt(KEYWORDS.size()));
    }

    private void broadcastDuelStatus(ContestDuel duel) {
        try {
            DuelStatusMessage msg = new DuelStatusMessage();
            msg.setDuelId(duel.getId());
            msg.setContestId(duel.getContestId());
            msg.setStatus(duel.getStatus());
            msg.setCurrentRound(duel.getCurrentRound());
            msg.setCurrentKeyword(duel.getCurrentKeyword());
            msg.setPlayerAScore(duel.getPlayerAScore());
            msg.setPlayerBScore(duel.getPlayerBScore());
            msg.setDuelWinnerId(duel.getWinnerId());
            msg.setTimestamp(LocalDateTime.now());
            messagingTemplate.convertAndSend(
                    "/topic/contest/" + duel.getContestId() + "/duel/" + duel.getId(), msg);
        } catch (Exception e) {
            log.warn("对抗状态广播失败，duelId={}", duel.getId(), e);
        }
    }

    private ContestDuelResponse convertToResponse(ContestDuel duel, boolean includeRounds) {
        ContestDuelResponse resp = new ContestDuelResponse();
        BeanUtils.copyProperties(duel, resp);
        resp.setDuelId(duel.getId());

        // 批量查询昵称
        List<Long> userIds = List.of(duel.getPlayerAId(), duel.getPlayerBId());
        Map<Long, String> nicknameMap = userIds.isEmpty() ? Map.of()
                : userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u ->
                        u.getNickname() != null ? u.getNickname() : "未知用户"));
        resp.setPlayerANickname(nicknameMap.getOrDefault(duel.getPlayerAId(), "未知用户"));
        resp.setPlayerBNickname(nicknameMap.getOrDefault(duel.getPlayerBId(), "未知用户"));

        if (includeRounds) {
            resp.setRounds(getDuelRounds(duel.getId()));
        }
        return resp;
    }

    private ContestDuelRoundResponse convertRoundToResponse(ContestDuelRound round) {
        ContestDuelRoundResponse resp = new ContestDuelRoundResponse();
        BeanUtils.copyProperties(round, resp);
        resp.setRoundId(round.getId());
        return resp;
    }
}
