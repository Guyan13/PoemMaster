package com.poemaster.controller.poetry;

import com.poemaster.dto.Result;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.poetry.*;
import com.poemaster.service.poetry.GuessPoemService;
import com.poemaster.service.poetry.PoetryCreationService;
import com.poemaster.service.poetry.PoetryGameService;
import com.poemaster.util.SecurityUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PoetryGameControllerTest {

    @Mock
    private PoetryGameService poetryGameService;

    @Mock
    private PoetryCreationService poetryCreationService;

    @Mock
    private GuessPoemService guessPoemService;

    @InjectMocks
    private PoetryGameController poetryGameController;

    @Test
    void generateCreation_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            AiCreationGenerateResponse response = new AiCreationGenerateResponse();
            response.setInspiration("灵感");
            when(poetryCreationService.generateCreation(eq(1L), any(AiCreationGenerateRequest.class)))
                    .thenReturn(response);

            AiCreationGenerateRequest request = new AiCreationGenerateRequest();
            request.setTheme("春");
            Result<AiCreationGenerateResponse> result = poetryGameController.generateCreation(request);

            assertEquals(200, result.getCode());
            assertEquals("灵感", result.getData().getInspiration());
        }
    }

    @Test
    void reviewCreation_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            AiReviewResult review = new AiReviewResult();
            review.setTotal(90);
            when(poetryCreationService.reviewCreation(eq(1L), any(AiCreationReviewRequest.class)))
                    .thenReturn(review);

            AiCreationReviewRequest request = new AiCreationReviewRequest();
            request.setTheme("春");
            request.setContent("春眠不觉晓");
            Result<AiReviewResult> result = poetryGameController.reviewCreation(request);

            assertEquals(200, result.getCode());
            assertEquals(90, result.getData().getTotal());
        }
    }

    @Test
    void triggerAiReview_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            doNothing().when(poetryCreationService).triggerAiReview(1L, 1L);

            Result<Void> result = poetryGameController.triggerAiReview(1L);

            assertEquals(200, result.getCode());
        }
    }

    @Test
    void getQuestions_returnsSuccess() {
        when(guessPoemService.getQuestions()).thenReturn(Collections.emptyList());

        Result<List<GuessPoemQuestionResponse>> result = poetryGameController.getQuestions();

        assertEquals(200, result.getCode());
        assertTrue(result.getData().isEmpty());
    }

    @Test
    void startSession_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            GuessPoemSessionStartResponse response = new GuessPoemSessionStartResponse();
            response.setSessionId("session-1");
            when(guessPoemService.startSession(1L)).thenReturn(response);

            Result<GuessPoemSessionStartResponse> result = poetryGameController.startSession();

            assertEquals(200, result.getCode());
            assertEquals("session-1", result.getData().getSessionId());
        }
    }

    @Test
    void finishSession_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            GuessPoemSessionFinishResponse response = new GuessPoemSessionFinishResponse();
            response.setCorrectCount(3);
            when(guessPoemService.finishSession(eq(1L), any(GuessPoemSessionFinishRequest.class)))
                    .thenReturn(response);

            GuessPoemSessionFinishRequest request = new GuessPoemSessionFinishRequest();
            Result<GuessPoemSessionFinishResponse> result = poetryGameController.finishSession(request);

            assertEquals(200, result.getCode());
            assertEquals(3, result.getData().getCorrectCount());
        }
    }

    @Test
    void getWrongBook_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            when(guessPoemService.getWrongBook(1L)).thenReturn(Collections.emptyList());

            Result<List<GuessPoemWrongBookResponse>> result = poetryGameController.getWrongBook();

            assertEquals(200, result.getCode());
            assertTrue(result.getData().isEmpty());
        }
    }

    @Test
    void getGuessHistory_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            when(guessPoemService.getHistory(1L, 1, 20))
                    .thenReturn(PageResult.of(Collections.emptyList(), 0L, 1, 20));

            Result<PageResult<GuessPoemHistoryResponse>> result = poetryGameController.getGuessHistory(1, 20);

            assertEquals(200, result.getCode());
            assertEquals(0L, result.getData().getTotal());
        }
    }

    @Test
    void generateImages_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            GuessPoemImageResponse response = new GuessPoemImageResponse();
            response.setImageUrl("http://example.com/img.png");
            when(guessPoemService.generateImages(eq(1L), any(GuessPoemImageRequest.class)))
                    .thenReturn(response);

            GuessPoemImageRequest request = new GuessPoemImageRequest();
            Result<GuessPoemImageResponse> result = poetryGameController.generateImages(request);

            assertEquals(200, result.getCode());
            assertEquals("http://example.com/img.png", result.getData().getImageUrl());
        }
    }
}
