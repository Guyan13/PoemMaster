package com.poemaster.service.contest.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.contest.*;
import com.poemaster.entity.contest.ContestPractice;
import com.poemaster.entity.contest.ContestQuestion;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.contest.ContestPracticeMapper;
import com.poemaster.mapper.contest.ContestQuestionMapper;
import com.poemaster.service.contest.ContestPracticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContestPracticeServiceImpl implements ContestPracticeService {

    private final ContestPracticeMapper contestPracticeMapper;
    private final ContestQuestionMapper contestQuestionMapper;

    @Override
    public PracticeStartResponse startPractice(Long userId, Long contestId) {
        List<ContestQuestion> questions = contestQuestionMapper.selectList(
                new LambdaQueryWrapper<ContestQuestion>()
                        .eq(ContestQuestion::getContestId, contestId)
                        .eq(ContestQuestion::getDeleted, 0));
        if (questions.isEmpty()) {
            throw new BusinessException("该赛事暂无练习题目");
        }
        Collections.shuffle(questions);
        List<ContestQuestion> selected = questions.subList(0, Math.min(5, questions.size()));

        ContestPractice practice = new ContestPractice();
        practice.setContestId(contestId);
        practice.setUserId(userId);
        practice.setStatus("in_progress");
        practice.setTotalQuestions(selected.size());
        practice.setCorrectCount(0);
        practice.setScore(0);
        contestPracticeMapper.insert(practice);

        List<ContestQuestionResponse> questionResponses = selected.stream()
                .map(this::convertQuestion)
                .toList();

        PracticeStartResponse response = new PracticeStartResponse();
        response.setPracticeId(practice.getId());
        response.setQuestions(questionResponses);
        response.setTotal(questionResponses.size());
        return response;
    }

    @Override
    public Boolean submitAnswer(Long userId, PracticeSubmitRequest request) {
        ContestPractice practice = contestPracticeMapper.selectById(request.getPracticeId());
        if (practice == null || practice.getDeleted() == 1) {
            throw new BusinessException("练习不存在");
        }
        if (!practice.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }
        if (!"in_progress".equals(practice.getStatus())) {
            throw new BusinessException("练习已结束");
        }

        ContestQuestion question = contestQuestionMapper.selectById(request.getQuestionId());
        boolean correct = question != null && question.getAnswer().equals(request.getAnswer());
        if (correct) {
            practice.setCorrectCount(practice.getCorrectCount() + 1);
            practice.setScore(practice.getScore() + question.getScore());
            contestPracticeMapper.updateById(practice);
        }
        return correct;
    }

    @Override
    public PracticeResultResponse finishPractice(Long userId, Long practiceId) {
        ContestPractice practice = contestPracticeMapper.selectById(practiceId);
        if (practice == null || practice.getDeleted() == 1) {
            throw new BusinessException("练习不存在");
        }
        if (!practice.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }
        if (!"in_progress".equals(practice.getStatus())) {
            throw new BusinessException("练习已结束");
        }

        practice.setStatus("finished");
        practice.setFinishedAt(LocalDateTime.now());
        contestPracticeMapper.updateById(practice);

        return buildResult(practice);
    }

    @Override
    public PracticeResultResponse getResult(Long userId, Long practiceId) {
        ContestPractice practice = contestPracticeMapper.selectById(practiceId);
        if (practice == null || practice.getDeleted() == 1) {
            throw new BusinessException("练习不存在");
        }
        if (!practice.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }
        return buildResult(practice);
    }

    @Override
    public PageResult<PracticeResultResponse> getHistory(Long userId, int page, int size) {
        Page<ContestPractice> pageParam = new Page<>(page, size);
        Page<ContestPractice> result = contestPracticeMapper.selectPage(pageParam,
                new LambdaQueryWrapper<ContestPractice>()
                        .eq(ContestPractice::getUserId, userId)
                        .eq(ContestPractice::getDeleted, 0)
                        .orderByDesc(ContestPractice::getCreatedAt));
        List<PracticeResultResponse> list = result.getRecords().stream()
                .map(this::buildResult)
                .toList();
        return PageResult.of(list, result.getTotal(), (int) result.getCurrent(), (int) result.getSize());
    }

    private ContestQuestionResponse convertQuestion(ContestQuestion q) {
        ContestQuestionResponse r = new ContestQuestionResponse();
        r.setQuestionId(q.getId());
        r.setQuestionType(q.getQuestionType());
        r.setContent(q.getContent());
        r.setTimeLimitSeconds(q.getTimeLimitSeconds());
        return r;
    }

    private PracticeResultResponse buildResult(ContestPractice practice) {
        PracticeResultResponse response = new PracticeResultResponse();
        response.setPracticeId(practice.getId());
        response.setTotalQuestions(practice.getTotalQuestions());
        response.setCorrectCount(practice.getCorrectCount());
        response.setScore(practice.getScore());
        response.setEarnedPoints(practice.getCorrectCount() * 5);
        return response;
    }
}
