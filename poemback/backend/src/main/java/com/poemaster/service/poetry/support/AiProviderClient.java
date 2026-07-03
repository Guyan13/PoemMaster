package com.poemaster.service.poetry.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.poemaster.config.AiProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class AiProviderClient {

    private static final int CONNECT_TIMEOUT_MS = 10000;
    private static final int READ_TIMEOUT_MS = 60000;
    private static final int IMAGE_POLL_MAX = 30;
    private static final int IMAGE_POLL_MS = 3000;

    private final AiProperties aiProperties;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public JsonNode completeJson(String systemPrompt, String userPrompt,
                                 double temperature, int maxTokens) {
        if (!isAvailable()) {
            throw new RuntimeException("AI provider not available");
        }
        try {
            Map<String, Object> requestBody = Map.of(
                    "model", aiProperties.getModel(),
                    "temperature", temperature,
                    "max_tokens", maxTokens,
                    "messages", java.util.List.of(
                            Map.of("role", "system", "content", systemPrompt),
                            Map.of("role", "user", "content", userPrompt)
                    ),
                    "response_format", Map.of("type", "json_object")
            );

            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(CONNECT_TIMEOUT_MS);
            factory.setReadTimeout(READ_TIMEOUT_MS);
            RestTemplate template = new RestTemplate(factory);

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + aiProperties.getApiKey());
            headers.set("Content-Type", "application/json");
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            String endpoint = aiProperties.getBaseUrl().replaceAll("/+$", "") + "/chat/completions";
            ResponseEntity<String> response = template.exchange(
                    endpoint, HttpMethod.POST, entity, String.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new RuntimeException("AI provider returned status " + response.getStatusCode());
            }

            JsonNode root = objectMapper.readTree(response.getBody());
            String content = root.path("choices").get(0).path("message").path("content").asText();
            return extractJson(content);
        } catch (Exception e) {
            log.error("AI completeJson call failed", e);
            throw new RuntimeException("AI completeJson call failed", e);
        }
    }

    public String text(JsonNode data, String... keys) {
        if (data == null) {
            return "";
        }
        for (String key : keys) {
            JsonNode node = data.path(key);
            if (node.isTextual() && !node.asText().isBlank()) {
                return node.asText();
            }
        }
        return "";
    }

    public Map<String, Object> textMeta() {
        return Map.of(
                "source", "ai",
                "model", aiProperties.getModel(),
                "provider", "chat-completions"
        );
    }

    public String generateImage(String prompt, String negativePrompt) {
        if (!isImageAvailable()) {
            throw new RuntimeException("AI image provider not available");
        }
        AiProperties.Image img = aiProperties.getImage();
        String apiKey = img.getApiKey() != null && !img.getApiKey().isBlank()
                ? img.getApiKey() : aiProperties.getApiKey();

        try {
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(CONNECT_TIMEOUT_MS);
            factory.setReadTimeout(60000);
            RestTemplate template = new RestTemplate(factory);

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("Content-Type", "application/json");
            headers.set("X-DashScope-Async", "enable");

            Map<String, Object> input = new java.util.LinkedHashMap<>();
            input.put("prompt", prompt);
            if (negativePrompt != null && !negativePrompt.isBlank()) {
                input.put("negative_prompt", negativePrompt);
            }
            Map<String, Object> parameters = new java.util.LinkedHashMap<>();
            parameters.put("size", "1024*1024");
            parameters.put("n", 1);
            Map<String, Object> requestBody = new java.util.LinkedHashMap<>();
            requestBody.put("model", img.getModel());
            requestBody.put("input", input);
            requestBody.put("parameters", parameters);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = template.exchange(
                    img.getEndpoint(), HttpMethod.POST, entity, String.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new RuntimeException("AI image task creation returned status " + response.getStatusCode());
            }

            JsonNode root = objectMapper.readTree(response.getBody());
            String taskId = root.path("output").path("task_id").asText();
            if (taskId.isBlank()) {
                taskId = root.path("output").path("taskId").asText();
            }
            if (taskId.isBlank()) {
                String url = root.path("output").path("results").path(0).path("url").asText("");
                if (!url.isBlank()) return url;
                throw new RuntimeException("No task_id in image generation response");
            }

            String taskUrl = img.getTaskEndpoint().replaceAll("/+$", "") + "/" + taskId;
            HttpEntity<Void> getEntity = new HttpEntity<>(headers);

            for (int i = 0; i < IMAGE_POLL_MAX; i++) {
                Thread.sleep(IMAGE_POLL_MS);
                ResponseEntity<String> taskResp = restTemplate.exchange(
                        taskUrl, HttpMethod.GET, getEntity, String.class);
                if (taskResp.getStatusCode().is2xxSuccessful() && taskResp.getBody() != null) {
                    JsonNode taskRoot = objectMapper.readTree(taskResp.getBody());
                    JsonNode output = taskRoot.path("output");
                    String status = output.path("task_status").asText("");
                    if (status.isBlank()) {
                        status = output.path("taskStatus").asText("");
                    }
                    if ("SUCCEEDED".equals(status)) {
                        JsonNode results = output.path("results");
                        if (results.isArray() && results.size() > 0) {
                            String url = results.get(0).path("url").asText("");
                            if (!url.isBlank()) return url;
                            url = results.get(0).path("code").asText("");
                            if (!url.isBlank()) return url;
                        }
                    } else if ("FAILED".equals(status)) {
                        throw new RuntimeException("AI image task failed: " + output.path("message").asText(""));
                    }
                }
            }
            throw new RuntimeException("AI image task timeout");
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("AI generateImage call failed", e);
            throw new RuntimeException("AI generateImage call failed", e);
        }
    }

    public Map<String, Object> imageMeta(int generatedCount, int requestedCount) {
        AiProperties.Image img = aiProperties.getImage();
        return Map.of(
                "source", "ai",
                "provider", "dashscope-image",
                "model", img != null ? img.getModel() : null,
                "generatedCount", generatedCount,
                "requestedCount", requestedCount
        );
    }

    private boolean isAvailable() {
        return aiProperties.isEnabled()
                && aiProperties.getApiKey() != null
                && !aiProperties.getApiKey().isBlank();
    }

    private boolean isImageAvailable() {
        if (!isAvailable()) {
            return false;
        }
        AiProperties.Image img = aiProperties.getImage();
        return img != null && img.isEnabled()
                && (img.getApiKey() != null || aiProperties.getApiKey() != null);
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
}
