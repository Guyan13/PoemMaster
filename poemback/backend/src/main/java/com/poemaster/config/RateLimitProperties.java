package com.poemaster.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 基础限流配置。
 */
@Data
@Component
@ConfigurationProperties(prefix = "poemaster.rate-limit")
public class RateLimitProperties {

    private boolean enabled = true;
    private int authLimit = 10;
    private int smsLimit = 3;
    private int examLimit = 60;
    private int windowSeconds = 60;
}
