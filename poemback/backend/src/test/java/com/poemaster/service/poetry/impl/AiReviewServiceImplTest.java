package com.poemaster.service.poetry.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.poemaster.config.AiProperties;
import com.poemaster.dto.poetry.AiReviewResult;
import com.poemaster.entity.poetry.PoetryCreation;
import com.poemaster.mapper.poetry.PoetryCreationMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiReviewServiceImplTest {

    @Mock
    private AiProperties aiProperties;

    @Mock
    private PoetryCreationMapper poetryCreationMapper;

    @Mock
    private RestTemplate restTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private AiReviewServiceImpl aiReviewService;

    @Test
    void review_whenUnavailable_returnsNull() {
        when(aiProperties.isEnabled()).thenReturn(false);

        AiReviewResult result = aiReviewService.review("春", "春风又绿江南岸");

        assertNull(result);
        verifyNoInteractions(restTemplate);
    }

    @Test
    void review_whenApiReturnsValidJson_returnsResult() {
        when(aiProperties.isEnabled()).thenReturn(true);
        when(aiProperties.getApiKey()).thenReturn("sk-test");
        when(aiProperties.getBaseUrl()).thenReturn("https://dashscope.aliyuncs.com/compatible-mode/v1");
        when(aiProperties.getModel()).thenReturn("qwen-max");

        String inner = "{\"total\":88,\"overall\":\"意境深远\","
                + "\"items\":[{\"label\":\"格律\",\"value\":85,\"message\":\"建议\"}]}";
        String aiResponse = "{\"choices\":[{\"message\":{\"content\":\""
                + inner.replace("\"", "\\\"")
                + "\"}}]}";
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
                .thenReturn(ResponseEntity.ok(aiResponse));

        AiReviewResult result = aiReviewService.review("春", "春风又绿江南岸");

        assertNotNull(result);
        assertEquals(88, result.getTotal());
        assertEquals("意境深远", result.getOverall());
        assertNotNull(result.getItems());
        assertEquals(1, result.getItems().size());
        assertEquals("格律", result.getItems().get(0).getLabel());
        assertEquals(85, result.getItems().get(0).getValue());
    }

    @Test
    void reviewAsync_whenUnavailable_doesNothing() {
        when(aiProperties.isEnabled()).thenReturn(false);

        aiReviewService.reviewAsync(1L, "春", "春风又绿江南岸");

        verifyNoInteractions(restTemplate);
        verifyNoInteractions(poetryCreationMapper);
    }

    @Test
    void reviewAsync_whenApiFails_catchesSilently() {
        when(aiProperties.isEnabled()).thenReturn(true);
        when(aiProperties.getApiKey()).thenReturn("sk-test");
        when(aiProperties.getBaseUrl()).thenReturn("https://dashscope.aliyuncs.com/compatible-mode/v1");
        when(aiProperties.getModel()).thenReturn("qwen-max");
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
                .thenThrow(new RuntimeException("connection timeout"));

        assertDoesNotThrow(() -> aiReviewService.reviewAsync(1L, "春", "春风又绿江南岸"));
        verify(poetryCreationMapper, never()).updateById(any(PoetryCreation.class));
    }

    @Test
    void reviewAsync_whenSuccess_updatesCreation() {
        when(aiProperties.isEnabled()).thenReturn(true);
        when(aiProperties.getApiKey()).thenReturn("sk-test");
        when(aiProperties.getBaseUrl()).thenReturn("https://dashscope.aliyuncs.com/compatible-mode/v1");
        when(aiProperties.getModel()).thenReturn("qwen-max");

        String inner = "{\"total\":92,\"overall\":\"优秀\","
                + "\"items\":[{\"label\":\"格律\",\"value\":90,\"message\":\"平仄工整\"}]}";
        String aiResponse = "{\"choices\":[{\"message\":{\"content\":\""
                + inner.replace("\"", "\\\"")
                + "\"}}]}";
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
                .thenReturn(ResponseEntity.ok(aiResponse));

        aiReviewService.reviewAsync(1L, "春", "春风又绿江南岸");

        verify(poetryCreationMapper).updateById(argThat(c ->
                c.getId().equals(1L)
                        && c.getAiScore().equals(92)
                        && c.getAiComment().contains("优秀")));
    }
}
