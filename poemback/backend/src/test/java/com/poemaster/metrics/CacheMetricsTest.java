package com.poemaster.metrics;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CacheMetricsTest {

    private SimpleMeterRegistry registry;
    private CacheMetrics cacheMetrics;

    @BeforeEach
    void setUp() {
        registry = new SimpleMeterRegistry();
        cacheMetrics = new CacheMetrics(registry);
    }

    @Test
    void recordHit_incrementsCounter() {
        cacheMetrics.recordHit("ranking");
        assertEquals(1.0, registry.counter("cache.hit", "cache", "ranking").count());
    }

    @Test
    void recordMiss_incrementsCounter() {
        cacheMetrics.recordMiss("ranking");
        assertEquals(1.0, registry.counter("cache.miss", "cache", "ranking").count());
    }

    @Test
    void recordPenetrationBlocked_incrementsCounter() {
        cacheMetrics.recordPenetrationBlocked("ranking");
        assertEquals(1.0, registry.counter("cache.penetration.blocked", "cache", "ranking").count());
    }

    @Test
    void recordAccessTime_recordsTimer() {
        cacheMetrics.recordAccessTime("ranking", 15);
        assertEquals(1, registry.timer("cache.access", "cache", "ranking").count());
    }
}
