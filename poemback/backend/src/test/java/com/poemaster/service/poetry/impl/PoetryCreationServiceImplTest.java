package com.poemaster.service.poetry.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.poemaster.dto.poetry.AiCreationGenerateRequest;
import com.poemaster.dto.poetry.AiCreationGenerateResponse;
import com.poemaster.dto.poetry.AiCreationReviewRequest;
import com.poemaster.dto.poetry.AiReviewResult;
import com.poemaster.entity.poetry.PoetryCreation;
import com.poemaster.mapper.poetry.PoetryCreationMapper;
import com.poemaster.service.poetry.AiReviewService;
import com.poemaster.service.poetry.support.AiProviderClient;
import com.poemaster.service.review.ContentReviewService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PoetryCreationServiceImplTest {

    @Mock
    private PoetryCreationMapper poetryCreationMapper;

    @Mock
    private ContentReviewService contentReviewService;

    @Mock
    private AiReviewService aiReviewService;

    @Mock
    private AiProviderClient aiProviderClient;

    @InjectMocks
    private PoetryCreationServiceImpl poetryCreationService;

    @Test
    void generateCreation_returnsAiPoem() throws Exception {
        AiCreationGenerateRequest request = new AiCreationGenerateRequest();
        request.setTheme("春");
        request.setMode("五言绝句");
        when(aiProviderClient.completeJson(anyString(), anyString(), anyDouble(), anyInt()))
                .thenReturn(new ObjectMapper().readTree("{\"poem\":\"春风入故园\",\"words\":[\"春风\"],\"tip\":\"炼字\"}"));
        when(aiProviderClient.text(any(), any(String[].class))).thenAnswer(invocation -> {
            com.fasterxml.jackson.databind.JsonNode node = invocation.getArgument(0);
            for (int index = 1; index < invocation.getArguments().length; index++) {
                String field = invocation.getArgument(index);
                String value = node.path(field).asText("").trim();
                if (!value.isBlank()) {
                    return value;
                }
            }
            return "";
        });
        when(aiProviderClient.textMeta()).thenReturn(Map.of("source", "ai", "model", "qwen"));

        AiCreationGenerateResponse response = poetryCreationService.generateCreation(1L, request);

        assertNotNull(response);
        assertEquals("春风入故园", response.getPoem());
        assertEquals("ai", response.getAiMeta().get("source"));
    }

    @Test
    void reviewCreation_delegatesToAiReviewService() {
        AiReviewResult expected = new AiReviewResult();
        expected.setTotal(88);
        expected.setOverall("意境优美，用词精当");

        when(aiReviewService.review(anyString(), anyString())).thenReturn(expected);

        AiCreationReviewRequest request = new AiCreationReviewRequest();
        request.setTheme("春");
        request.setTitle("春日");
        request.setContent("春眠不觉晓，处处闻啼鸟。");

        AiReviewResult result = poetryCreationService.reviewCreation(1L, request);

        assertNotNull(result);
        assertEquals(88, result.getTotal());
        verify(aiReviewService).review("春", "春眠不觉晓，处处闻啼鸟。");
    }
}
