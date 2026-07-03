package com.poemaster.service.contest;

import com.poemaster.dto.contest.*;
import com.poemaster.entity.contest.ContestFinalAnswer;

import java.util.List;

public interface ContestFinalService {

    void generateFinal(Long contestId);

    ContestFinalResponse getMyFinal(Long userId, Long contestId);

    ContestFinalResponse getFinalDetail(Long finalId);

    void startFinal(Long finalId);

    ContestFinalAnswer submitAnswer(Long userId, Long finalId, Integer roundNumber,
                                     FinalAnswerRequest request);

    void submitCreation(Long userId, Long finalId, FinalCreationRequest request);

    List<RankingEntry> getRanking(Long finalId);

    void completeFinal(Long finalId);
}
