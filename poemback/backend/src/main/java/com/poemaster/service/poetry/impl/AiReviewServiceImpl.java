package com.poemaster.service.poetry.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.poemaster.config.AiProperties;
import com.poemaster.dto.poetry.AiReviewResult;
import com.poemaster.entity.poetry.PoetryCreation;
import com.poemaster.mapper.poetry.PoetryCreationMapper;
import com.poemaster.service.poetry.AiReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiReviewServiceImpl implements AiReviewService {

    private static final int CONNECT_TIMEOUT_MS = 10000;
    private static final int READ_TIMEOUT_MS = 30000;
    private static final int MAX_TOKENS = 700;
    private static final double TEMPERATURE = 0.35;

    private final AiProperties aiProperties;
    private final PoetryCreationMapper poetryCreationMapper;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Async("notificationExecutor")
    public void reviewAsync(Long creationId, String theme, String content) {
        if (!isAvailable()) {
            log.debug("AI review unavailable, skip creationId={}", creationId);
            return;
        }
        try {
            AiReviewResult result = doReview(theme, content);
            if (result != null && result.getTotal() != null) {
                PoetryCreation update = new PoetryCreation();
                update.setId(creationId);
                update.setAiScore(result.getTotal());
                update.setAiComment(buildComment(result));
                poetryCreationMapper.updateById(update);
                log.debug("AI review completed for creationId={}, score={}",
                        creationId, result.getTotal());
            }
        } catch (Exception e) {
            log.warn("AI review failed for creationId={}: {}", creationId, e.getMessage());
        }
    }

    @Override
    public AiReviewResult review(String theme, String content) {
        if (!isAvailable()) {
            return null;
        }
        return doReview(theme, content);
    }

    private boolean isAvailable() {
        return aiProperties.isEnabled()
                && aiProperties.getApiKey() != null
                && !aiProperties.getApiKey().isBlank();
    }

    private AiReviewResult doReview(String theme, String content) {
        try {
            String systemPrompt = String.join("\n", List.of(
                    "你是严格但鼓励型的中文诗词评审专家。",
                    "必须基于用户提交的真实作品评分，不得给固定分，不得凭空替用户改写全文。",
                    "评分范围 0 到 100，四项为格律、用词、内容、意境。",
                    "只返回 JSON，不要 Markdown，不要解释。JSON 结构为"
                            + " {\"total\":88,\"overall\":\"总评一句话\","
                            + "\"items\":[{\"label\":\"格律\",\"value\":88,\"message\":\"建议\"},"
                            + "{\"label\":\"用词\",\"value\":88,\"message\":\"建议\"},"
                            + "{\"label\":\"内容\",\"value\":88,\"message\":\"建议\"},"
                            + "{\"label\":\"意境\",\"value\":88,\"message\":\"建议\"}]}。"
            ));
            String userPrompt = String.join("\n", List.of(
                    "主题：" + (theme != null ? theme : "未填写"),
                    "作品内容：\n" + content,
                    "请给出客观评分和可执行修改建议。"
            ));

            final Map<String, Object> requestBody = Map.of(
                    "model", aiProperties.getModel(),
                    "temperature", TEMPERATURE,
                    "max_tokens", MAX_TOKENS,
                    "messages", List.of(
                            Map.of("role", "system", "content", systemPrompt),
                            Map.of("role", "user", "content", userPrompt)
                    ),
                    "response_format", Map.of("type", "json_object")
            );

            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(CONNECT_TIMEOUT_MS);
            factory.setReadTimeout(READ_TIMEOUT_MS);
            restTemplate.setRequestFactory(factory);

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + aiProperties.getApiKey());
            headers.set("Content-Type", "application/json");
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            String endpoint = aiProperties.getBaseUrl().replaceAll("/+$", "") + "/chat/completions";
            ResponseEntity<String> response = restTemplate.exchange(
                    endpoint, HttpMethod.POST, entity, String.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new RuntimeException("AI provider returned status "
                        + response.getStatusCode());
            }

            JsonNode root = objectMapper.readTree(response.getBody());
            String aiContent = root.path("choices").get(0).path("message").path("content").asText();
            JsonNode data = extractJson(aiContent);

            AiReviewResult result = new AiReviewResult();
            result.setTotal(clampScore(data.path("total").asInt()));
            result.setOverall(data.path("overall").asText(null));

            JsonNode itemsNode = data.path("items");
            List<AiReviewResult.Item> items = new ArrayList<>();
            if (itemsNode.isArray()) {
                for (JsonNode itemNode : itemsNode) {
                    AiReviewResult.Item item = new AiReviewResult.Item();
                    item.setLabel(itemNode.path("label").asText("评分项"));
                    item.setValue(clampScore(itemNode.path("value").asInt()));
                    item.setMessage(itemNode.path("message").asText(""));
                    items.add(item);
                }
            }
            result.setItems(items);
            result.setAiMeta(Map.of("source", "ai", "model", aiProperties.getModel(), "provider", "chat-completions"));
            return result;
        } catch (Exception e) {
            throw new RuntimeException("AI review call failed", e);
        }
    }

    private JsonNode extractJson(String content) throws Exception {
        if (content == null) {
            return null;
        }
        String text = content.trim();
        if (text.contains("```")) {
            int start = text.indexOf("```");
            int jsonStart = text.indexOf('{', start);
            int jsonEnd = text.lastIndexOf('}');
            if (jsonStart != -1 && jsonEnd != -1 && jsonEnd > jsonStart) {
                return objectMapper.readTree(text.substring(jsonStart, jsonEnd + 1));
            }
        }
        return objectMapper.readTree(text);
    }

    private int clampScore(int value) {
        return Math.min(100, Math.max(0, value));
    }

    private String buildComment(AiReviewResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append(result.getOverall());
        if (result.getItems() != null && !result.getItems().isEmpty()) {
            sb.append(" ");
            for (AiReviewResult.Item item : result.getItems()) {
                sb.append(item.getLabel()).append(": ")
                        .append(item.getMessage()).append("；");
            }
        }
        return sb.toString();
    }
}
