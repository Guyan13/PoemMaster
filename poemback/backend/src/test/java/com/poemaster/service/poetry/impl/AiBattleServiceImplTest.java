package com.poemaster.service.poetry.impl;

import com.poemaster.config.AiProperties;
import com.poemaster.dto.poetry.*;
import com.poemaster.exception.BusinessException;
import com.poemaster.service.poetry.support.AiProviderClient;
import com.poemaster.util.RedisCacheHelper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiBattleServiceImplTest {

    @Mock
    private RedisCacheHelper redisCacheHelper;

    @Mock
    private AiProperties aiProperties;

    @Mock
    private AiProviderClient aiProviderClient;

    @InjectMocks
    private AiBattleServiceImpl aiBattleService;

    @Test
    void startBattle_returnsResponse() {
        doNothing().when(redisCacheHelper).setObject(anyString(), any(), anyLong(), any(TimeUnit.class));

        AiBattleStartRequest request = new AiBattleStartRequest();
        request.setKeyword("春");

        AiBattleResponse response = aiBattleService.startBattle(1L, request);

        assertNotNull(response);
        assertEquals("春", response.getKeyword());
        assertEquals("playing", response.getStatus());
        assertEquals(5, response.getTotalRounds());
    }

    @Test
    void getBattle_returnsResponse() {
        Map<String, Object> battle = Map.of(
                "battleId", "test-id",
                "userId", 1L,
                "keyword", "春",
                "status", "playing",
                "currentRound", 1,
                "totalRounds", 5,
                "playerScore", 0,
                "aiScore", 0,
                "rounds", java.util.Collections.emptyList()
        );
        when(redisCacheHelper.getObject(anyString(), any(Class.class))).thenReturn(battle);

        AiBattleResponse response = aiBattleService.getBattle("test-id");

        assertNotNull(response);
        assertEquals("春", response.getKeyword());
    }

    @Test
    void submitPlayerAnswer_valid_updatesScore() {
        java.util.Map<String, Object> battle = new java.util.HashMap<>();
        battle.put("battleId", "test-id");
        battle.put("userId", 1L);
        battle.put("keyword", "春");
        battle.put("status", "playing");
        battle.put("currentRound", 1);
        battle.put("totalRounds", 5);
        battle.put("playerScore", 0);
        battle.put("aiScore", 0);
        battle.put("rounds", new java.util.ArrayList<>());

        when(redisCacheHelper.getObject(anyString(), any(Class.class))).thenReturn(battle);
        doNothing().when(redisCacheHelper).setObject(anyString(), any(), anyLong(), any(TimeUnit.class));

        AiBattleSubmitRequest request = new AiBattleSubmitRequest();
        request.setContent("春眠不觉晓");

        AiBattleActionResponse response = aiBattleService.submitPlayerAnswer(1L, "test-id", request);

        assertNotNull(response);
        assertEquals(10, response.getPlayerScore());
    }

    @Test
    void getAiStatus_returnsResponse() {
        when(aiProperties.isEnabled()).thenReturn(true);
        when(aiProperties.getApiKey()).thenReturn("test-key");
        when(aiProperties.getModel()).thenReturn("qwen-max");

        AiProviderStatusResponse response = aiBattleService.getAiStatus();

        assertNotNull(response);
        assertTrue(response.getConfigured());
    }
}
