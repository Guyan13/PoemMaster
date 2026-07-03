package com.poemaster.controller.health;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;
import java.time.Instant;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 生产探活接口，供负载均衡和运维监控使用。
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class HealthController {

    private final DataSource dataSource;
    private final StringRedisTemplate redisTemplate;
    private final Environment environment;

    @Value("${spring.application.name:poemaster-backend}")
    private String applicationName;

    @Value("${project.version:1.0.0}")
    private String version;

    @GetMapping("/health")
    public Map<String, Object> liveness() {
        Map<String, Object> body = baseBody("UP");
        body.put("checks", Map.of("application", "UP"));
        return body;
    }

    @GetMapping("/ready")
    public ResponseEntity<Map<String, Object>> readiness() {
        Map<String, Object> checks = new LinkedHashMap<>();
        checks.put("database", checkDatabase());
        checks.put("redis", checkRedis());

        boolean up = checks.values().stream().allMatch("UP"::equals);
        Map<String, Object> body = baseBody(up ? "UP" : "DOWN");
        body.put("checks", checks);
        return ResponseEntity.status(up ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }

    @GetMapping("/api/v1/health")
    public Map<String, Object> apiHealth() {
        return liveness();
    }

    @GetMapping("/api/v1/ready")
    public ResponseEntity<Map<String, Object>> apiReady() {
        return readiness();
    }

    private Map<String, Object> baseBody(String status) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status);
        body.put("service", applicationName);
        body.put("version", version);
        body.put("profiles", Arrays.asList(environment.getActiveProfiles()));
        body.put("timestamp", Instant.now().toString());
        return body;
    }

    private String checkDatabase() {
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("SELECT 1");
            return "UP";
        } catch (Exception e) {
            return "DOWN";
        }
    }

    private String checkRedis() {
        try {
            String pong = redisTemplate.execute((RedisCallback<String>) connection -> connection.ping());
            return pong == null || pong.isBlank() ? "DOWN" : "UP";
        } catch (Exception e) {
            return "DOWN";
        }
    }
}
