package com.poemaster.controller.contest;

import com.poemaster.dto.Result;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.contest.*;
import com.poemaster.service.contest.*;
import com.poemaster.util.SecurityUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContestControllerPracticeTest {

    @Mock
    private ContestService contestService;

    @Mock
    private ContestDuelService contestDuelService;

    @Mock
    private ContestFinalService contestFinalService;

    @Mock
    private ContestPracticeService contestPracticeService;

    @InjectMocks
    private ContestController contestController;

    @Test
    void startPractice_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            PracticeStartResponse response = new PracticeStartResponse();
            response.setPracticeId(100L);
            when(contestPracticeService.startPractice(1L, 1L)).thenReturn(response);

            Result<PracticeStartResponse> result = contestController.startPractice(1L);

            assertEquals(200, result.getCode());
            assertEquals(100L, result.getData().getPracticeId());
        }
    }

    @Test
    void submitPractice_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            when(contestPracticeService.submitAnswer(eq(1L), any(PracticeSubmitRequest.class))).thenReturn(true);

            PracticeSubmitRequest request = new PracticeSubmitRequest();
            Result<Boolean> result = contestController.submitPractice(request);

            assertEquals(200, result.getCode());
            assertTrue(result.getData());
        }
    }

    @Test
    void finishPractice_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            PracticeResultResponse response = new PracticeResultResponse();
            response.setScore(80);
            when(contestPracticeService.finishPractice(1L, 1L)).thenReturn(response);

            Result<PracticeResultResponse> result = contestController.finishPractice(1L);

            assertEquals(200, result.getCode());
            assertEquals(80, result.getData().getScore());
        }
    }

    @Test
    void getPracticeResult_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            PracticeResultResponse response = new PracticeResultResponse();
            response.setScore(60);
            when(contestPracticeService.getResult(1L, 1L)).thenReturn(response);

            Result<PracticeResultResponse> result = contestController.getPracticeResult(1L);

            assertEquals(200, result.getCode());
            assertEquals(60, result.getData().getScore());
        }
    }

    @Test
    void getPracticeHistory_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            when(contestPracticeService.getHistory(1L, 1, 20))
                    .thenReturn(PageResult.of(Collections.emptyList(), 0L, 1, 20));

            Result<PageResult<PracticeResultResponse>> result = contestController.getPracticeHistory(1, 20);

            assertEquals(200, result.getCode());
            assertEquals(0L, result.getData().getTotal());
        }
    }
}
