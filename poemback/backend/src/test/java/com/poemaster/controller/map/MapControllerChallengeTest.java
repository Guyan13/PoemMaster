package com.poemaster.controller.map;

import com.poemaster.dto.Result;
import com.poemaster.dto.map.*;
import com.poemaster.service.map.MapChallengeService;
import com.poemaster.service.map.MapService;
import com.poemaster.util.SecurityUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapControllerChallengeTest {

    @Mock
    private MapService mapService;

    @Mock
    private MapChallengeService mapChallengeService;

    @InjectMocks
    private MapController mapController;

    @Test
    void startChallenge_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            ChallengeStartResponse response = new ChallengeStartResponse();
            response.setChallengeId(100L);
            when(mapChallengeService.startChallenge(1L, 1L)).thenReturn(response);

            Result<ChallengeStartResponse> result = mapController.startChallenge(1L);

            assertEquals(200, result.getCode());
            assertEquals(100L, result.getData().getChallengeId());
        }
    }

    @Test
    void submitChallenge_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            ChallengeSubmitResponse response = new ChallengeSubmitResponse();
            response.setCorrect(true);
            when(mapChallengeService.submitAnswer(eq(1L), any(ChallengeSubmitRequest.class))).thenReturn(response);

            ChallengeSubmitRequest request = new ChallengeSubmitRequest();
            request.setChallengeId(1L);
            Result<ChallengeSubmitResponse> result = mapController.submitChallenge(request);

            assertEquals(200, result.getCode());
            assertTrue(result.getData().getCorrect());
        }
    }

    @Test
    void finishChallenge_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            ChallengeResultResponse response = new ChallengeResultResponse();
            response.setScore(80);
            when(mapChallengeService.finishChallenge(1L, 1L)).thenReturn(response);

            Result<ChallengeResultResponse> result = mapController.finishChallenge(1L);

            assertEquals(200, result.getCode());
            assertEquals(80, result.getData().getScore());
        }
    }

    @Test
    void getChallengeResult_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            ChallengeResultResponse response = new ChallengeResultResponse();
            response.setScore(60);
            when(mapChallengeService.getResult(1L, 1L)).thenReturn(response);

            Result<ChallengeResultResponse> result = mapController.getChallengeResult(1L);

            assertEquals(200, result.getCode());
            assertEquals(60, result.getData().getScore());
        }
    }
}
