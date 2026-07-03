package com.poemaster.service.poetry;

import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.poetry.*;

import java.util.List;

public interface GuessPoemService {

    GuessPoemQuestionResponse getQuestion();

    Boolean submitAnswer(Long questionId, GuessPoemAnswerRequest request);

    List<GuessPoemQuestionResponse> getQuestions();

    GuessPoemSessionStartResponse startSession(Long userId);

    GuessPoemSessionFinishResponse finishSession(Long userId, GuessPoemSessionFinishRequest request);

    List<GuessPoemWrongBookResponse> getWrongBook(Long userId);

    PageResult<GuessPoemHistoryResponse> getHistory(Long userId, int page, int size);

    GuessPoemImageResponse generateImages(Long userId, GuessPoemImageRequest request);
}
