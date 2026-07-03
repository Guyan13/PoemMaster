package com.poemaster.service.poetry;

import com.poemaster.dto.poetry.MatchResponse;

public interface FlowerCommandMatchService {

    MatchResponse startMatch(Long userId, String keyword, String mode);

    MatchResponse getMatchStatus(Long userId, String matchId);

    void cancelMatch(Long userId, String matchId);
}
