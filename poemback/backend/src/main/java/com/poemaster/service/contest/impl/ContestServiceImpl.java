package com.poemaster.service.contest.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.contest.*;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.poemaster.entity.contest.Contest;
import com.poemaster.entity.contest.ContestAnswer;
import com.poemaster.entity.contest.ContestQuestion;
import com.poemaster.entity.contest.ContestRegistration;
import com.poemaster.entity.contest.ContestStageLog;
import com.poemaster.entity.user.User;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.contest.ContestAnswerMapper;
import com.poemaster.mapper.contest.ContestMapper;
import com.poemaster.mapper.contest.ContestQuestionMapper;
import com.poemaster.mapper.contest.ContestRegistrationMapper;
import com.poemaster.mapper.contest.ContestStageLogMapper;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.dto.contest.RankingUpdateMessage;
import com.poemaster.service.contest.ContestService;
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
public class ContestServiceImpl implements ContestService {

    private final ContestMapper contestMapper;
    private final ContestRegistrationMapper registrationMapper;
    private final ContestQuestionMapper questionMapper;
    private final ContestAnswerMapper answerMapper;
    private final ContestStageLogMapper stageLogMapper;
    private final UserMapper userMapper;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public List<ContestResponse> listContests(String stage) {
        LambdaQueryWrapper<Contest> wrapper = new LambdaQueryWrapper<Contest>()
                .eq(Contest::getDeleted, 0)
                .orderByDesc(Contest::getCreatedAt);
        if (stage != null && !stage.isEmpty()) {
            wrapper.eq(Contest::getStage, stage);
        }
        return contestMapper.selectList(wrapper).stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public ContestResponse getContestDetail(Long contestId, Long userId) {
        Contest contest = contestMapper.selectById(contestId);
        if (contest == null || contest.getDeleted() == 1) {
            throw new BusinessException("赛事不存在");
        }
        ContestResponse response = convertToResponse(contest);
        if (userId != null) {
            ContestRegistration reg = registrationMapper.selectOne(
                    new LambdaQueryWrapper<ContestRegistration>()
                            .eq(ContestRegistration::getContestId, contestId)
                            .eq(ContestRegistration::getUserId, userId)
                            .eq(ContestRegistration::getDeleted, 0));
            response.setIsRegistered(reg != null);
        }
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(Long userId, Long contestId) {
        Contest contest = contestMapper.selectById(contestId);
        validateContestForRegistration(contest);

        ContestRegistration exist = registrationMapper.selectOne(
                new LambdaQueryWrapper<ContestRegistration>()
                        .eq(ContestRegistration::getContestId, contestId)
                        .eq(ContestRegistration::getUserId, userId)
                        .eq(ContestRegistration::getDeleted, 0));
        if (exist != null) {
            throw new BusinessException("已报名该赛事");
        }

        // 扣除报名积分
        User user = userMapper.selectById(userId);
        validateUserPointsForRegistration(user, contest.getEntryFeePoints());

        ContestRegistration registration = new ContestRegistration();
        registration.setContestId(contestId);
        registration.setUserId(userId);
        registration.setStatus("registered");
        registration.setScore(0);
        registrationMapper.insert(registration);
    }

    private void validateContestForRegistration(Contest contest) {
        if (contest == null || contest.getDeleted() == 1) {
            throw new BusinessException("赛事不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        if (contest.getRegistrationStart() != null && now.isBefore(contest.getRegistrationStart())) {
            throw new BusinessException("报名尚未开始");
        }
        if (contest.getRegistrationEnd() != null && now.isAfter(contest.getRegistrationEnd())) {
            throw new BusinessException("报名已结束");
        }
    }

    private void validateUserPointsForRegistration(User user, Integer entryFeePoints) {
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        Integer entryFee = entryFeePoints != null ? entryFeePoints : 0;
        if (entryFee > 0) {
            if (user.getTotalPoints() == null || user.getTotalPoints() < entryFee) {
                throw new BusinessException("积分不足，无法报名");
            }
            user.setTotalPoints(user.getTotalPoints() - entryFee);
            userMapper.updateById(user);
        }
    }

    @Override
    public List<ContestQuestionResponse> getQuestions(Long userId, Long contestId) {
        // 校验已报名
        ContestRegistration reg = registrationMapper.selectOne(
                new LambdaQueryWrapper<ContestRegistration>()
                        .eq(ContestRegistration::getContestId, contestId)
                        .eq(ContestRegistration::getUserId, userId)
                        .eq(ContestRegistration::getDeleted, 0));
        if (reg == null) {
            throw new BusinessException(403, "未报名该赛事");
        }

        List<ContestQuestion> questions = questionMapper.selectList(
                new LambdaQueryWrapper<ContestQuestion>()
                        .eq(ContestQuestion::getContestId, contestId)
                        .eq(ContestQuestion::getDeleted, 0));
        return questions.stream()
                .map(this::convertQuestion)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean submitAnswer(Long userId, Long contestId, Long questionId, ContestAnswerRequest request) {
        ContestQuestion question = questionMapper.selectById(questionId);
        if (question == null || !contestId.equals(question.getContestId())) {
            throw new BusinessException("题目不存在");
        }

        boolean correct = question.getAnswer().equals(request.getAnswer().trim());
        int score = correct ? question.getScore() : 0;

        ContestAnswer answer = new ContestAnswer();
        answer.setContestId(contestId);
        answer.setUserId(userId);
        answer.setQuestionId(questionId);
        answer.setUserAnswer(request.getAnswer());
        answer.setIsCorrect(correct);
        answer.setScore(score);
        answer.setAnswerTimeMs(request.getAnswerTimeMs());
        answerMapper.insert(answer);

        // 更新用户总分
        if (correct) {
            ContestRegistration reg = registrationMapper.selectOne(
                    new LambdaQueryWrapper<ContestRegistration>()
                            .eq(ContestRegistration::getContestId, contestId)
                            .eq(ContestRegistration::getUserId, userId)
                            .eq(ContestRegistration::getDeleted, 0));
            if (reg != null) {
                reg.setScore(reg.getScore() + score);
                registrationMapper.updateById(reg);
            }
        }

        // 答题后广播实时排名更新
        broadcastRanking(contestId);

        return correct;
    }

    private void broadcastRanking(Long contestId) {
        try {
            List<RankingEntry> ranking = getRanking(contestId);
            RankingUpdateMessage message = new RankingUpdateMessage();
            message.setContestId(contestId);
            message.setRanking(ranking);
            message.setTimestamp(LocalDateTime.now());
            messagingTemplate.convertAndSend("/topic/contest/" + contestId + "/ranking", message);
        } catch (Exception e) {
            // 广播失败不影响答题逻辑
            log.warn("排名广播失败，contestId={}", contestId, e);
        }
    }

    @Override
    public List<RankingEntry> getRanking(Long contestId) {
        List<ContestRegistration> registrations = registrationMapper.selectList(
                new LambdaQueryWrapper<ContestRegistration>()
                        .eq(ContestRegistration::getContestId, contestId)
                        .eq(ContestRegistration::getDeleted, 0)
                        .orderByDesc(ContestRegistration::getScore));

        // 批量查询用户，避免 N+1
        List<Long> userIds = registrations.stream()
                .map(ContestRegistration::getUserId)
                .distinct()
                .toList();
        Map<Long, User> userMap;
        if (userIds.isEmpty()) {
            userMap = Map.of();
        } else {
            userMap = userMapper.selectBatchIds(userIds).stream()
                    .collect(Collectors.toMap(User::getId, u -> u));
        }

        List<RankingEntry> ranking = new ArrayList<>();
        int rank = 1;
        for (ContestRegistration reg : registrations) {
            RankingEntry entry = new RankingEntry();
            entry.setUserId(reg.getUserId());
            User user = userMap.get(reg.getUserId());
            entry.setNickname(user != null ? user.getNickname() : "未知用户");
            entry.setScore(reg.getScore());
            entry.setCorrectCount(getCorrectCount(reg.getUserId(), contestId));
            entry.setTotalTimeMs(getTotalTime(reg.getUserId(), contestId));
            entry.setRank(rank++);
            ranking.add(entry);
        }
        return ranking;
    }

    private int getCorrectCount(Long userId, Long contestId) {
        return answerMapper.selectCount(
                new LambdaQueryWrapper<ContestAnswer>()
                        .eq(ContestAnswer::getContestId, contestId)
                        .eq(ContestAnswer::getUserId, userId)
                        .eq(ContestAnswer::getIsCorrect, true)
                        .eq(ContestAnswer::getDeleted, 0)).intValue();
    }

    private int getTotalTime(Long userId, Long contestId) {
        List<ContestAnswer> answers = answerMapper.selectList(
                new LambdaQueryWrapper<ContestAnswer>()
                        .eq(ContestAnswer::getContestId, contestId)
                        .eq(ContestAnswer::getUserId, userId)
                        .eq(ContestAnswer::getDeleted, 0));
        return answers.stream()
                .filter(a -> a.getAnswerTimeMs() != null)
                .mapToInt(a -> a.getAnswerTimeMs())
                .sum();
    }

    private ContestResponse convertToResponse(Contest contest) {
        ContestResponse response = new ContestResponse();
        BeanUtils.copyProperties(contest, response);
        response.setIsRegistered(false);
        return response;
    }

    private ContestQuestionResponse convertQuestion(ContestQuestion q) {
        ContestQuestionResponse response = new ContestQuestionResponse();
        response.setQuestionId(q.getId());
        response.setQuestionType(q.getQuestionType());
        response.setContent(q.getContent());
        if (q.getOptions() != null && !q.getOptions().isEmpty()) {
            response.setOptions(List.of(q.getOptions().split(",")));
        }
        response.setTimeLimitSeconds(q.getTimeLimitSeconds());
        return response;
    }

    @Override
    public List<Contest> findActiveContests() {
        return contestMapper.selectList(
                new LambdaQueryWrapper<Contest>()
                        .ne(Contest::getStage, "ended")
                        .eq(Contest::getDeleted, 0));
    }

    @Override
    public boolean updateStage(Long contestId, String oldStage, String newStage) {
        int updated = contestMapper.update(null,
                new UpdateWrapper<Contest>()
                        .eq("id", contestId)
                        .eq("stage", oldStage)
                        .set("stage", newStage));
        return updated > 0;
    }

    @Override
    public void saveStageLog(ContestStageLog log) {
        stageLogMapper.insert(log);
    }
}
