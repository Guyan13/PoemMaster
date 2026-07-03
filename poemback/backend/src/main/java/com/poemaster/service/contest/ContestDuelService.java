package com.poemaster.service.contest;

import com.poemaster.dto.contest.ContestDuelResponse;
import com.poemaster.dto.contest.ContestDuelRoundResponse;
import com.poemaster.dto.contest.DuelAnswerRequest;

import java.util.List;

public interface ContestDuelService {

    void generateDuels(Long contestId);

    ContestDuelResponse getMyDuel(Long userId, Long contestId);

    ContestDuelResponse getDuelDetail(Long duelId);

    void startDuel(Long duelId);

    ContestDuelRoundResponse submitAnswer(Long userId, Long duelId, Integer roundNumber, DuelAnswerRequest request);

    List<ContestDuelRoundResponse> getDuelRounds(Long duelId);
}
