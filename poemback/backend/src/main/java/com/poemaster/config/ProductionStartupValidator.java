package com.poemaster.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * 生产环境启动前安全校验，避免默认密钥或开放跨域进入正式环境。
 */
@Component
public class ProductionStartupValidator implements ApplicationRunner {

    private static final String DEFAULT_JWT_SECRET = "poemaster-default-secret-key-change-in-production";

    private final Environment environment;
    private final String jwtSecret;
    private final String allowedOrigins;

    public ProductionStartupValidator(Environment environment,
                                       @Value("${poemaster.jwt.secret}") String jwtSecret,
                                       @Value("${poemaster.cors.allowed-origins:}") String allowedOrigins) {
        this.environment = environment;
        this.jwtSecret = jwtSecret;
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!isProdProfile()) {
            return;
        }
        if (DEFAULT_JWT_SECRET.equals(jwtSecret) || jwtSecret.length() < 32) {
            throw new IllegalStateException("生产环境必须配置长度不少于32位的 JWT_SECRET");
        }
        if (allowedOrigins == null || allowedOrigins.isBlank() || allowedOrigins.contains("*")) {
            throw new IllegalStateException("生产环境必须配置明确的 CORS_ALLOWED_ORIGINS，不能使用通配符");
        }
    }

    private boolean isProdProfile() {
        return Arrays.asList(environment.getActiveProfiles()).contains("prod");
    }
}
