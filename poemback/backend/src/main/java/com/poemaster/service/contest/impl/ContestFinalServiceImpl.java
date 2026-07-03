package com.poemaster.service.contest.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.contest.*;
import com.poemaster.dto.poetry.AiReviewResult;
import com.poemaster.entity.contest.*;
import com.poemaster.entity.user.User;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.contest.*;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.contest.ContestFinalService;
import com.poemaster.service.poetry.AiReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContestFinalServiceImpl implements ContestFinalService {

    private static final int TOTAL_ROUNDS = 5;
    private static final int BASE_SCORE_PER_ROUND = 10;
    private static final int SPEED_BONUS = 5;

    private final ContestFinalMapper finalMapper;
    private final ContestFinalParticipantMapper participantMapper;
    private final ContestFinalRoundMapper roundMapper;
    private final ContestFinalAnswerMapper answerMapper;
    private final ContestFinalCreationMapper creationMapper;
    private final ContestDuelMapper duelMapper;
    private final ContestQuestionMapper questionMapper;
    private final UserMapper userMapper;
    private final SimpMessagingTemplate messagingTemplate;
    private final AiReviewService aiReviewService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateFinal(Long contestId) {
        List<ContestDuel> duels = duelMapper.selectList(
                new LambdaQueryWrapper<ContestDuel>()
                        .eq(ContestDuel::getContestId, contestId)
                        .eq(ContestDuel::getStatus, "completed")
                        .eq(ContestDuel::getDeleted, 0));

        Set<Long> winnerIds = duels.stream()
                .map(ContestDuel::getWinnerId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (winnerIds.isEmpty()) {
            throw new BusinessException("暂无半决赛胜者，无法生成总决赛");
        }

        ContestFinal exist = finalMapper.selectOne(
                new LambdaQueryWrapper<ContestFinal>()
                        .eq(ContestFinal::getContestId, contestId)
                        .eq(ContestFinal::getDeleted, 0));
        if (exist != null) {
            throw new BusinessException("总决赛已存在");
        }

        ContestFinal contestFinal = new ContestFinal();
        contestFinal.setContestId(contestId);
        contestFinal.setStatus("pending");
        contestFinal.setCurrentRound(0);
        contestFinal.setTotalRounds(TOTAL_ROUNDS);
        finalMapper.insert(contestFinal);

        for (Long userId : winnerIds) {
            ContestFinalParticipant p = new ContestFinalParticipant();
            p.setFinalId(contestFinal.getId());
            p.setUserId(userId);
            p.setQuizScore(0);
            p.setCreationScore(0);
            p.setTotalScore(0);
            participantMapper.insert(p);
        }
    }

    @Override
    public ContestFinalResponse getMyFinal(Long userId, Long contestId) {
        ContestFinal contestFinal = finalMapper.selectOne(
                new LambdaQueryWrapper<ContestFinal>()
                        .eq(ContestFinal::getContestId, contestId)
                        .eq(ContestFinal::getDeleted, 0));
        if (contestFinal == null) {
            return null;
        }
        return convertToResponse(contestFinal, true);
    }

    @Override
    public ContestFinalResponse getFinalDetail(Long finalId) {
        ContestFinal contestFinal = finalMapper.selectById(finalId);
        if (contestFinal == null || contestFinal.getDeleted() == 1) {
            throw new BusinessException("总决赛不存在");
        }
        return convertToResponse(contestFinal, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startFinal(Long finalId) {
        ContestFinal contestFinal = finalMapper.selectById(finalId);
        if (contestFinal == null || contestFinal.getDeleted() == 1) {
            throw new BusinessException("总决赛不存在");
        }
        if (!"pending".equals(contestFinal.getStatus())) {
            throw new BusinessException("总决赛已启动或已结束");
        }

        // 随机抽取题库
        List<ContestQuestion> questions = questionMapper.selectList(
                new LambdaQueryWrapper<ContestQuestion>()
                        .eq(ContestQuestion::getContestId, contestFinal.getContestId())
                        .eq(ContestQuestion::getDeleted, 0));
        if (questions.size() < TOTAL_ROUNDS) {
            throw new BusinessException("题库题目不足，无法启动总决赛");
        }
        List<ContestQuestion> shuffled = new ArrayList<>(questions);
        Collections.shuffle(shuffled);
        List<ContestQuestion> selected = shuffled.subList(0, TOTAL_ROUNDS);

        for (int i = 0; i < selected.size(); i++) {
            ContestFinalRound round = new ContestFinalRound();
            round.setFinalId(finalId);
            round.setRoundNumber(i + 1);
            round.setQuestionId(selected.get(i).getId());
            round.setStatus("pending");
            roundMapper.insert(round);
        }

        contestFinal.setStatus("ongoing");
        contestFinal.setCurrentRound(1);
        contestFinal.setStartedAt(LocalDateTime.now());
        finalMapper.updateById(contestFinal);

        startRound(contestFinal, 1);
        broadcastFinalStatus(contestFinal);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ContestFinalAnswer submitAnswer(Long userId, Long finalId, Integer roundNumber,
                                            FinalAnswerRequest request) {
        ContestFinal contestFinal = finalMapper.selectById(finalId);
        if (contestFinal == null || contestFinal.getDeleted() == 1) {
            throw new BusinessException("总决赛不存在");
        }
        if (!"ongoing".equals(contestFinal.getStatus())) {
            throw new BusinessException("总决赛未在进行中");
        }
        if (!contestFinal.getCurrentRound().equals(roundNumber)) {
            throw new BusinessException("回合号不匹配");
        }

        validateParticipant(userId, finalId);

        ContestFinalRound round = roundMapper.selectOne(
                new LambdaQueryWrapper<ContestFinalRound>()
                        .eq(ContestFinalRound::getFinalId, finalId)
                        .eq(ContestFinalRound::getRoundNumber, roundNumber)
                        .eq(ContestFinalRound::getDeleted, 0));
        if (round == null) {
            throw new BusinessException("回合不存在");
        }
        if (!"ongoing".equals(round.getStatus())) {
            throw new BusinessException("回合未开始或已结束");
        }

        // 检查是否已提交
        ContestFinalAnswer existAnswer = answerMapper.selectOne(
                new LambdaQueryWrapper<ContestFinalAnswer>()
                        .eq(ContestFinalAnswer::getRoundId, round.getId())
                        .eq(ContestFinalAnswer::getUserId, userId)
                        .eq(ContestFinalAnswer::getDeleted, 0));
        if (existAnswer != null) {
            throw new BusinessException("已提交过答案");
        }

        // 判题
        ContestQuestion question = questionMapper.selectById(round.getQuestionId());
        boolean correct = judgeAnswer(question, request.getAnswer());

        ContestFinalAnswer answer = new ContestFinalAnswer();
        answer.setRoundId(round.getId());
        answer.setUserId(userId);
        answer.setUserAnswer(request.getAnswer());
        answer.setIsCorrect(correct);
        answer.setTimeMs(request.getTimeMs());
        answer.setScore(0);
        answerMapper.insert(answer);

        // 判断回合是否结束（所有人都提交了，或超时——简化：所有人提交即结算）
        List<ContestFinalParticipant> participants = participantMapper.selectList(
                new LambdaQueryWrapper<ContestFinalParticipant>()
                        .eq(ContestFinalParticipant::getFinalId, finalId)
                        .eq(ContestFinalParticipant::getDeleted, 0));
        long submittedCount = answerMapper.selectCount(
                new LambdaQueryWrapper<ContestFinalAnswer>()
                        .eq(ContestFinalAnswer::getRoundId, round.getId())
                        .eq(ContestFinalAnswer::getDeleted, 0));
        if (submittedCount >= participants.size()) {
            settleRound(contestFinal, round, participants);
            proceedToNextRound(contestFinal);
        }

        broadcastFinalStatus(contestFinal);
        return answer;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitCreation(Long userId, Long finalId, FinalCreationRequest request) {
        ContestFinal contestFinal = finalMapper.selectById(finalId);
        if (contestFinal == null || contestFinal.getDeleted() == 1) {
            throw new BusinessException("总决赛不存在");
        }
        if (!"ongoing".equals(contestFinal.getStatus()) && !"creation".equals(contestFinal.getStatus())) {
            throw new BusinessException("总决赛不在创作提交阶段");
        }

        validateParticipant(userId, finalId);

        ContestFinalCreation exist = creationMapper.selectOne(
                new LambdaQueryWrapper<ContestFinalCreation>()
                        .eq(ContestFinalCreation::getFinalId, finalId)
                        .eq(ContestFinalCreation::getUserId, userId)
                        .eq(ContestFinalCreation::getDeleted, 0));
        if (exist != null) {
            throw new BusinessException("已提交过创作");
        }

        ContestFinalCreation creation = new ContestFinalCreation();
        creation.setFinalId(finalId);
        creation.setUserId(userId);
        creation.setTheme(request.getTheme());
        creation.setContent(request.getContent());

        // AI 评分
        AiReviewResult result = aiReviewService.review(request.getTheme(), request.getContent());
        if (result != null && result.getTotal() != null) {
            creation.setAiScore(result.getTotal());
            creation.setAiComment(buildAiComment(result));
        }
        creationMapper.insert(creation);

        // 更新参赛者创作分
        ContestFinalParticipant participant = participantMapper.selectOne(
                new LambdaQueryWrapper<ContestFinalParticipant>()
                        .eq(ContestFinalParticipant::getFinalId, finalId)
                        .eq(ContestFinalParticipant::getUserId, userId)
                        .eq(ContestFinalParticipant::getDeleted, 0));
        if (participant != null) {
            participant.setCreationScore(creation.getAiScore() != null ? creation.getAiScore() : 0);
            participant.setTotalScore(participant.getQuizScore() + participant.getCreationScore());
            participantMapper.updateById(participant);
        }

        broadcastFinalStatus(contestFinal);
    }

    @Override
    public List<RankingEntry> getRanking(Long finalId) {
        List<ContestFinalParticipant> list = participantMapper.selectList(
                new LambdaQueryWrapper<ContestFinalParticipant>()
                        .eq(ContestFinalParticipant::getFinalId, finalId)
                        .eq(ContestFinalParticipant::getDeleted, 0)
                        .orderByDesc(ContestFinalParticipant::getTotalScore));

        List<Long> userIds = list.stream().map(ContestFinalParticipant::getUserId).toList();
        Map<Long, String> nicknameMap = userIds.isEmpty() ? Map.of()
                : userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId,
                        u -> u.getNickname() != null ? u.getNickname() : "未知用户"));

        List<RankingEntry> result = new ArrayList<>();
        int rank = 1;
        for (ContestFinalParticipant p : list) {
            RankingEntry entry = new RankingEntry();
            entry.setUserId(p.getUserId());
            entry.setNickname(nicknameMap.getOrDefault(p.getUserId(), "未知用户"));
            entry.setScore(p.getTotalScore());
            entry.setRank(rank++);
            result.add(entry);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeFinal(Long finalId) {
        ContestFinal contestFinal = finalMapper.selectById(finalId);
        if (contestFinal == null || contestFinal.getDeleted() == 1) {
            throw new BusinessException("总决赛不存在");
        }
        if (!"ongoing".equals(contestFinal.getStatus())) {
            throw new BusinessException("总决赛状态不正确");
        }

        List<ContestFinalParticipant> participants = new ArrayList<>(participantMapper.selectList(
                new LambdaQueryWrapper<ContestFinalParticipant>()
                        .eq(ContestFinalParticipant::getFinalId, finalId)
                        .eq(ContestFinalParticipant::getDeleted, 0)));

        // 按总分降序排名
        participants.sort((a, b) -> Integer.compare(
                b.getTotalScore() != null ? b.getTotalScore() : 0,
                a.getTotalScore() != null ? a.getTotalScore() : 0));

        int rank = 1;
        for (ContestFinalParticipant p : participants) {
            p.setRankNumber(rank++);
            participantMapper.updateById(p);
        }

        contestFinal.setStatus("completed");
        contestFinal.setEndedAt(LocalDateTime.now());
        finalMapper.updateById(contestFinal);

        broadcastFinalStatus(contestFinal);
    }

    private void validateParticipant(Long userId, Long finalId) {
        ContestFinalParticipant p = participantMapper.selectOne(
                new LambdaQueryWrapper<ContestFinalParticipant>()
                        .eq(ContestFinalParticipant::getFinalId, finalId)
                        .eq(ContestFinalParticipant::getUserId, userId)
                        .eq(ContestFinalParticipant::getDeleted, 0));
        if (p == null) {
            throw new BusinessException(403, "非总决赛参赛者");
        }
    }

    private void startRound(ContestFinal contestFinal, int roundNumber) {
        ContestFinalRound round = roundMapper.selectOne(
                new LambdaQueryWrapper<ContestFinalRound>()
                        .eq(ContestFinalRound::getFinalId, contestFinal.getId())
                        .eq(ContestFinalRound::getRoundNumber, roundNumber)
                        .eq(ContestFinalRound::getDeleted, 0));
        if (round != null) {
            round.setStatus("ongoing");
            round.setStartedAt(LocalDateTime.now());
            roundMapper.updateById(round);
        }
    }

    private boolean judgeAnswer(ContestQuestion question, String userAnswer) {
        if (question == null || userAnswer == null) {
            return false;
        }
        return userAnswer.trim().equalsIgnoreCase(question.getAnswer().trim());
    }

    private void settleRound(ContestFinal contestFinal, ContestFinalRound round,
                              List<ContestFinalParticipant> participants) {
        round.setStatus("completed");
        round.setEndedAt(LocalDateTime.now());
        roundMapper.updateById(round);

        List<ContestFinalAnswer> answers = answerMapper.selectList(
                new LambdaQueryWrapper<ContestFinalAnswer>()
                        .eq(ContestFinalAnswer::getRoundId, round.getId())
                        .eq(ContestFinalAnswer::getDeleted, 0));

        // 找出答对的人，按用时排序
        List<ContestFinalAnswer> correctAnswers = answers.stream()
                .filter(a -> Boolean.TRUE.equals(a.getIsCorrect()))
                .sorted(Comparator.comparingInt(a -> a.getTimeMs() != null ? a.getTimeMs() : Integer.MAX_VALUE))
                .toList();

        // 第一名速度奖
        for (int i = 0; i < correctAnswers.size(); i++) {
            ContestFinalAnswer ans = correctAnswers.get(i);
            int score = BASE_SCORE_PER_ROUND;
            if (i == 0) {
                score += SPEED_BONUS;
            }
            ans.setScore(score);
            answerMapper.updateById(ans);

            // 累加到参赛者抢答总分
            ContestFinalParticipant p = participants.stream()
                    .filter(part -> part.getUserId().equals(ans.getUserId()))
                    .findFirst().orElse(null);
            if (p != null) {
                p.setQuizScore(p.getQuizScore() + score);
                p.setTotalScore(p.getQuizScore() + (p.getCreationScore() != null ? p.getCreationScore() : 0));
                participantMapper.updateById(p);
            }
        }
    }

    private void proceedToNextRound(ContestFinal contestFinal) {
        if (contestFinal.getCurrentRound() >= contestFinal.getTotalRounds()) {
            // 抢答环节结束，进入创作环节
            return;
        }
        int nextRound = contestFinal.getCurrentRound() + 1;
        contestFinal.setCurrentRound(nextRound);
        finalMapper.updateById(contestFinal);
        startRound(contestFinal, nextRound);
    }

    private String buildAiComment(AiReviewResult result) {
        StringBuilder sb = new StringBuilder();
        if (result.getOverall() != null) {
            sb.append(result.getOverall());
        }
        if (result.getItems() != null && !result.getItems().isEmpty()) {
            sb.append(" ");
            for (AiReviewResult.Item item : result.getItems()) {
                sb.append(item.getLabel()).append(": ")
                        .append(item.getMessage()).append("；");
            }
        }
        return sb.toString();
    }

    private void broadcastFinalStatus(ContestFinal contestFinal) {
        try {
            FinalStatusMessage msg = new FinalStatusMessage();
            msg.setFinalId(contestFinal.getId());
            msg.setContestId(contestFinal.getContestId());
            msg.setStatus(contestFinal.getStatus());
            msg.setCurrentRound(contestFinal.getCurrentRound());

            ContestFinalRound currentRound = roundMapper.selectOne(
                    new LambdaQueryWrapper<ContestFinalRound>()
                            .eq(ContestFinalRound::getFinalId, contestFinal.getId())
                            .eq(ContestFinalRound::getRoundNumber, contestFinal.getCurrentRound())
                            .eq(ContestFinalRound::getDeleted, 0));
            if (currentRound != null) {
                msg.setCurrentQuestionId(currentRound.getQuestionId());
                ContestQuestion q = questionMapper.selectById(currentRound.getQuestionId());
                if (q != null) {
                    msg.setCurrentQuestionContent(q.getContent());
                }
            }

            msg.setTimestamp(LocalDateTime.now());
            messagingTemplate.convertAndSend(
                    "/topic/contest/" + contestFinal.getContestId() + "/final", msg);
        } catch (Exception e) {
            log.warn("总决赛状态广播失败，finalId={}", contestFinal.getId(), e);
        }
    }

    private ContestFinalResponse convertToResponse(ContestFinal contestFinal, boolean includeDetails) {
        ContestFinalResponse resp = new ContestFinalResponse();
        BeanUtils.copyProperties(contestFinal, resp);
        resp.setFinalId(contestFinal.getId());

        List<ContestFinalParticipant> participants = participantMapper.selectList(
                new LambdaQueryWrapper<ContestFinalParticipant>()
                        .eq(ContestFinalParticipant::getFinalId, contestFinal.getId())
                        .eq(ContestFinalParticipant::getDeleted, 0));

        List<Long> userIds = participants.stream().map(ContestFinalParticipant::getUserId).toList();
        Map<Long, String> nicknameMap = userIds.isEmpty() ? Map.of()
                : userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId,
                        u -> u.getNickname() != null ? u.getNickname() : "未知用户"));

        List<ContestFinalResponse.ParticipantEntry> pList = participants.stream().map(p -> {
            ContestFinalResponse.ParticipantEntry e = new ContestFinalResponse.ParticipantEntry();
            e.setUserId(p.getUserId());
            e.setNickname(nicknameMap.getOrDefault(p.getUserId(), "未知用户"));
            e.setQuizScore(p.getQuizScore());
            e.setCreationScore(p.getCreationScore());
            e.setTotalScore(p.getTotalScore());
            e.setRank(p.getRankNumber());
            return e;
        }).toList();
        resp.setParticipants(pList);

        if (includeDetails) {
            List<ContestFinalRound> rounds = roundMapper.selectList(
                    new LambdaQueryWrapper<ContestFinalRound>()
                            .eq(ContestFinalRound::getFinalId, contestFinal.getId())
                            .eq(ContestFinalRound::getDeleted, 0)
                            .orderByAsc(ContestFinalRound::getRoundNumber));
            resp.setRounds(rounds.stream().map(r -> {
                FinalRoundResponse fr = new FinalRoundResponse();
                BeanUtils.copyProperties(r, fr);
                fr.setRoundId(r.getId());
                ContestQuestion q = questionMapper.selectById(r.getQuestionId());
                if (q != null) {
                    fr.setQuestionContent(q.getContent());
                }
                return fr;
            }).toList());
        }
        return resp;
    }
}
