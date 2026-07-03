package com.poemaster.service.map.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.map.*;
import com.poemaster.entity.map.CityPoetry;
import com.poemaster.entity.map.MapChallenge;
import com.poemaster.entity.poetry.Poetry;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.map.CityPoetryMapper;
import com.poemaster.mapper.map.MapChallengeMapper;
import com.poemaster.mapper.poetry.PoetryMapper;
import com.poemaster.service.map.MapChallengeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MapChallengeServiceImpl implements MapChallengeService {

    private static final int CHALLENGE_SIZE = 5;

    private final MapChallengeMapper mapChallengeMapper;
    private final CityPoetryMapper cityPoetryMapper;
    private final PoetryMapper poetryMapper;

    @Override
    public ChallengeStartResponse startChallenge(Long userId, Long cityId) {
        CityPoetry city = cityPoetryMapper.selectById(cityId);
        if (city == null || city.getDeleted() == 1) {
            throw new BusinessException("城市不存在");
        }

        List<Poetry> all = poetryMapper.selectList(
                new LambdaQueryWrapper<Poetry>().eq(Poetry::getDeleted, 0));
        if (all.isEmpty()) {
            throw new BusinessException("题库为空");
        }

        Collections.shuffle(all);
        List<Poetry> selected = all.subList(0, Math.min(CHALLENGE_SIZE, all.size()));

        MapChallenge challenge = new MapChallenge();
        challenge.setUserId(userId);
        challenge.setCityId(cityId);
        challenge.setStatus("in_progress");
        challenge.setTotalQuestions(selected.size());
        challenge.setCorrectCount(0);
        challenge.setScore(0);
        mapChallengeMapper.insert(challenge);

        List<ChallengeStartResponse.ChallengeQuestion> questions = new ArrayList<>();
        for (Poetry p : selected) {
            ChallengeStartResponse.ChallengeQuestion q = new ChallengeStartResponse.ChallengeQuestion();
            q.setQuestionId(p.getId());
            q.setContent(p.getContent().substring(0, Math.min(20, p.getContent().length())) + "...");
            Set<String> opts = new LinkedHashSet<>();
            opts.add(p.getTitle());
            for (Poetry other : all) {
                if (!other.getTitle().equals(p.getTitle())) {
                    opts.add(other.getTitle());
                }
                if (opts.size() >= 4) {
                    break;
                }
            }
            List<String> optList = new ArrayList<>(opts);
            Collections.shuffle(optList);
            q.setOptions(optList);
            questions.add(q);
        }

        ChallengeStartResponse response = new ChallengeStartResponse();
        response.setChallengeId(challenge.getId());
        response.setQuestions(questions);
        response.setTotal(questions.size());
        return response;
    }

    @Override
    public ChallengeSubmitResponse submitAnswer(Long userId, ChallengeSubmitRequest request) {
        MapChallenge challenge = mapChallengeMapper.selectById(request.getChallengeId());
        if (challenge == null || challenge.getDeleted() == 1) {
            throw new BusinessException("挑战不存在");
        }
        if (!challenge.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }
        if (!"in_progress".equals(challenge.getStatus())) {
            throw new BusinessException("挑战已结束");
        }

        Poetry poetry = poetryMapper.selectById(request.getQuestionId());
        boolean correct = poetry != null && poetry.getTitle().equals(request.getAnswer());
        if (correct) {
            challenge.setCorrectCount(challenge.getCorrectCount() + 1);
            challenge.setScore(challenge.getScore() + 20);
            mapChallengeMapper.updateById(challenge);
        }

        ChallengeSubmitResponse response = new ChallengeSubmitResponse();
        response.setCorrect(correct);
        response.setCurrentScore(challenge.getScore());
        response.setRemaining(challenge.getTotalQuestions() - challenge.getCorrectCount());
        return response;
    }

    @Override
    public ChallengeResultResponse finishChallenge(Long userId, Long challengeId) {
        MapChallenge challenge = mapChallengeMapper.selectById(challengeId);
        if (challenge == null || challenge.getDeleted() == 1) {
            throw new BusinessException("挑战不存在");
        }
        if (!challenge.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }
        if (!"in_progress".equals(challenge.getStatus())) {
            throw new BusinessException("挑战已结束");
        }

        challenge.setStatus("finished");
        challenge.setFinishedAt(LocalDateTime.now());
        mapChallengeMapper.updateById(challenge);

        return buildResult(challenge);
    }

    @Override
    public ChallengeResultResponse getResult(Long userId, Long challengeId) {
        MapChallenge challenge = mapChallengeMapper.selectById(challengeId);
        if (challenge == null || challenge.getDeleted() == 1) {
            throw new BusinessException("挑战不存在");
        }
        if (!challenge.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }
        return buildResult(challenge);
    }

    private ChallengeResultResponse buildResult(MapChallenge challenge) {
        ChallengeResultResponse response = new ChallengeResultResponse();
        response.setChallengeId(challenge.getId());
        response.setTotalQuestions(challenge.getTotalQuestions());
        response.setCorrectCount(challenge.getCorrectCount());
        response.setScore(challenge.getScore());
        response.setEarnedPoints(challenge.getCorrectCount() * 10);

        CityPoetry city = cityPoetryMapper.selectById(challenge.getCityId());
        response.setCityName(city != null ? city.getCityName() : null);
        response.setCityUnlocked(challenge.getCorrectCount() * 2 > challenge.getTotalQuestions());
        return response;
    }
}
