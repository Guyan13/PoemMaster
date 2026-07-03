package com.poemaster.config;

import java.util.Set;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 接口限流配置属性。
 *
 * <p>基于 IP 维度的令牌桶限流参数，默认对认证相关敏感端点生效。
 */
@Configuration
@ConfigurationProperties(prefix = "poemaster.rate-limit")
@Data
public class RateLimitConfig {

    /** 是否启用限流。 */
    private boolean enabled = true;

    /** 令牌桶容量（同一窗口内允许的最大请求数）。 */
    private int capacity = 10;

    /** 令牌 refill 窗口时长（分钟）。 */
    private int durationMinutes = 1;

    /** 需要限流的 URI 路径集合。 */
    private Set<String> paths = Set.of(
        "/api/v1/auth/login",
        "/api/v1/auth/register",
        "/api/v1/auth/send-code"
    );
}
