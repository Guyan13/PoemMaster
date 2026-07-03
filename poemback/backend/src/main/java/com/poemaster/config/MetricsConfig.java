package com.poemaster.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.springframework.boot.actuate.autoconfigure.metrics.MeterRegistryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Micrometer 指标配置。
 *
 * <p>注册全局 tag 与自定义 MeterRegistryCustomizer，
 * 确保所有指标携带应用名称维度。
 */
@Configuration
public class MetricsConfig {

    @Bean
    MeterRegistryCustomizer<MeterRegistry> metricsCommonTags() {
        return registry -> registry.config().commonTags("application", "poemaster-backend");
    }

    /**
     * 非生产环境注册 SimpleMeterRegistry，便于本地测试。
     */
    @Bean
    @Profile("!prod")
    public SimpleMeterRegistry simpleMeterRegistry() {
        return new SimpleMeterRegistry();
    }
}
