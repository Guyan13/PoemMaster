package com.poemaster.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * AI 大模型配置属性。
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "poemaster.ai")
public class AiProperties {

    private String apiKey;
    private String baseUrl = "https://dashscope.aliyuncs.com/compatible-mode/v1";
    private String model = "qwen3.7-max-2026-05-20";
    private boolean enabled = true;
    private int connectTimeoutMs = 10000;
    private int readTimeoutMs = 60000;
    private int maxTokens = 900;
    private Boolean enableThinking = false;
    private Image image = new Image();

    @Data
    public static class Image {
        private String apiKey;
        private String endpoint = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text2image/image-synthesis";
        private String taskEndpoint = "https://dashscope.aliyuncs.com/api/v1/tasks";
        private String model = "wanx2.1-t2i-turbo";
        private String size = "1024*1024";
        private boolean enabled = true;
        private int timeoutMs = 120000;
        private int pollIntervalMs = 2500;
    }
}
