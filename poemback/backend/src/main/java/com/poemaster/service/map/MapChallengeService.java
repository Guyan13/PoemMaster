package com.poemaster.service.map;

import com.poemaster.dto.map.*;

public interface MapChallengeService {

    ChallengeStartResponse startChallenge(Long userId, Long cityId);

    ChallengeSubmitResponse submitAnswer(Long userId, ChallengeSubmitRequest request);

    ChallengeResultResponse finishChallenge(Long userId, Long challengeId);

    ChallengeResultResponse getResult(Long userId, Long challengeId);
}
