package com.poemaster.service.poetry;

import com.poemaster.dto.poetry.AiReviewResult;

/**
 * AI 诗词评审服务。
 */
public interface AiReviewService {

    /**
     * 异步触发 AI 评分，结果回写至 PoetryCreation。
     * 失败时静默降级，不抛异常。
     */
    void reviewAsync(Long creationId, String theme, String content);

    /**
     * 同步执行 AI 评分。
     */
    AiReviewResult review(String theme, String content);
}
