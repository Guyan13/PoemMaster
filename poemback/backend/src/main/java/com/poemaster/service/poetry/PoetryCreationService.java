package com.poemaster.service.poetry;

import com.poemaster.dto.poetry.*;

import java.util.List;

public interface PoetryCreationService {

    List<String> getThemes();

    CreationResponse create(Long userId, CreationRequest request);

    CreationResponse getById(Long id);

    void publish(Long userId, Long id);

    void triggerAiReview(Long userId, Long creationId);

    AiCreationGenerateResponse generateCreation(Long userId, AiCreationGenerateRequest request);

    AiReviewResult reviewCreation(Long userId, AiCreationReviewRequest request);

    List<CreationResponse> listByUser(Long userId);

    List<CreationRankingResponse> getRankings();

    CreationResponse updateCreation(Long userId, Long id, CreationUpdateRequest request);

    void deleteCreation(Long userId, Long id);
}
