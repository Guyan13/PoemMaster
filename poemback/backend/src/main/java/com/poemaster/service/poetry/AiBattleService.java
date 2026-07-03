package com.poemaster.service.poetry;

import com.poemaster.dto.poetry.*;

public interface AiBattleService {

    AiBattleResponse startBattle(Long userId, AiBattleStartRequest request);

    AiBattleResponse getBattle(String battleId);

    AiBattleActionResponse submitPlayerAnswer(Long userId, String battleId, AiBattleSubmitRequest request);

    AiBattleActionResponse triggerAiTurn(String battleId, Integer round);

    AiProviderStatusResponse getAiStatus();
}
