package com.poemaster.service.contest;

import com.poemaster.dto.contest.*;
import com.poemaster.entity.contest.Contest;
import com.poemaster.entity.contest.ContestStageLog;

import java.util.List;

public interface ContestService {

    List<ContestResponse> listContests(String stage);

    ContestResponse getContestDetail(Long contestId, Long userId);

    void register(Long userId, Long contestId);

    List<ContestQuestionResponse> getQuestions(Long userId, Long contestId);

    Boolean submitAnswer(Long userId, Long contestId, Long questionId, ContestAnswerRequest request);

    List<RankingEntry> getRanking(Long contestId);

    // --- Scheduler 专用方法 ---

    List<Contest> findActiveContests();

    boolean updateStage(Long contestId, String oldStage, String newStage);

    void saveStageLog(ContestStageLog log);
}
