package com.poemaster.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 缓存自定义指标。
 *
 * <p>注册缓存命中率、缓存穿透防护、缓存访问耗时等 Prometheus 指标。
 */
@Component
@RequiredArgsConstructor
public class CacheMetrics {

    private final MeterRegistry meterRegistry;

    private static final String CACHE_HIT = "cache.hit";
    private static final String CACHE_MISS = "cache.miss";
    private static final String CACHE_PENETRATION_BLOCKED = "cache.penetration.blocked";
    private static final String CACHE_ACCESS_TIMER = "cache.access";

    /**
     * 记录缓存命中。
     */
    public void recordHit(String cacheName) {
        Counter.builder(CACHE_HIT)
                .tag("cache", cacheName)
                .description("Cache hit count")
                .register(meterRegistry)
                .increment();
    }

    /**
     * 记录缓存未命中。
     */
    public void recordMiss(String cacheName) {
        Counter.builder(CACHE_MISS)
                .tag("cache", cacheName)
                .description("Cache miss count")
                .register(meterRegistry)
                .increment();
    }

    /**
     * 记录缓存穿透被拦截（空值占位符命中）。
     */
    public void recordPenetrationBlocked(String cacheName) {
        Counter.builder(CACHE_PENETRATION_BLOCKED)
                .tag("cache", cacheName)
                .description("Cache penetration blocked count")
                .register(meterRegistry)
                .increment();
    }

    /**
     * 记录缓存访问耗时。
     */
    public void recordAccessTime(String cacheName, long millis) {
        Timer.builder(CACHE_ACCESS_TIMER)
                .tag("cache", cacheName)
                .description("Cache access time in milliseconds")
                .register(meterRegistry)
                .record(millis, TimeUnit.MILLISECONDS);
    }
}
