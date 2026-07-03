package com.poemaster.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.poemaster.dto.Result;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 单机基础限流，保护高风险接口；集群部署时可替换为 Redis 计数器。
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimitProperties properties;
    private final ObjectMapper objectMapper;
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        Rule rule = resolveRule(request);
        if (!properties.isEnabled() || rule == null) {
            filterChain.doFilter(request, response);
            return;
        }

        String key = rule.name + ':' + clientIp(request) + ':' + request.getRequestURI();
        long now = System.currentTimeMillis();
        cleanup(now);
        Bucket bucket = buckets.compute(key, (ignored, current) -> nextBucket(current, now));
        if (bucket.count > rule.limit) {
            log.warn("rate limit exceeded key={} limit={} windowSeconds={}", key, rule.limit, properties.getWindowSeconds());
            response.setStatus(429);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType("application/json;charset=UTF-8");
            response.setHeader("Retry-After", String.valueOf(properties.getWindowSeconds()));
            response.getWriter().write(objectMapper.writeValueAsString(Result.error(429, "请求过于频繁，请稍后再试")));
            return;
        }

        filterChain.doFilter(request, response);
    }

    private Bucket nextBucket(Bucket current, long now) {
        long windowMs = properties.getWindowSeconds() * 1000L;
        if (current == null || now - current.windowStart >= windowMs) {
            return new Bucket(now, 1);
        }
        current.count += 1;
        return current;
    }

    private Rule resolveRule(HttpServletRequest request) {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        if (!"POST".equalsIgnoreCase(method)) {
            return null;
        }
        if (uri.equals("/api/v1/auth/sms-code")) {
            return new Rule("sms", properties.getSmsLimit());
        }
        if (uri.equals("/api/v1/auth/login") || uri.equals("/api/v1/auth/register") || uri.equals("/api/v1/auth/refresh")) {
            return new Rule("auth", properties.getAuthLimit());
        }
        if (uri.matches("/api/v1/levels/exams/\\d+/submit")) {
            return new Rule("exam", properties.getExamLimit());
        }
        return null;
    }

    private void cleanup(long now) {
        if (buckets.size() < 10000) {
            return;
        }
        long windowMs = properties.getWindowSeconds() * 1000L;
        Iterator<Map.Entry<String, Bucket>> iterator = buckets.entrySet().iterator();
        while (iterator.hasNext()) {
            if (now - iterator.next().getValue().windowStart >= windowMs) {
                iterator.remove();
            }
        }
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private static final class Rule {
        private final String name;
        private final int limit;

        private Rule(String name, int limit) {
            this.name = name;
            this.limit = limit;
        }
    }

    private static final class Bucket {
        private final long windowStart;
        private int count;

        private Bucket(long windowStart, int count) {
            this.windowStart = windowStart;
            this.count = count;
        }
    }
}
