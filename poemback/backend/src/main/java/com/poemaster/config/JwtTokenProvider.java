package com.poemaster.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * JWT 生成与校验组件。
 */
@Component
public class JwtTokenProvider {

    private final SecretKey secretKey;
    private final long accessExpirationMs;
    private final long refreshExpirationMs;

    public JwtTokenProvider(@Value("${poemaster.jwt.secret}") String secret,
                            @Value("${poemaster.jwt.expiration}") long accessExpirationMs,
                            @Value("${poemaster.jwt.refresh-expiration:604800000}") long refreshExpirationMs) {
        this.secretKey = Keys.hmacShaKeyFor(normalizeSecret(secret).getBytes(StandardCharsets.UTF_8));
        this.accessExpirationMs = accessExpirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    public String createAccessToken(Long userId, String username) {
        return createToken(userId, username, "access", accessExpirationMs);
    }

    public String createRefreshToken(Long userId, String username) {
        return createToken(userId, username, "refresh", refreshExpirationMs);
    }

    public Long parseUserId(String token) {
        return Long.valueOf(parseClaims(token).getSubject());
    }

    public boolean isAccessToken(String token) {
        return "access".equals(parseClaims(token).get("typ", String.class));
    }

    public boolean isRefreshToken(String token) {
        return "refresh".equals(parseClaims(token).get("typ", String.class));
    }

    public long getAccessExpiresInSeconds() {
        return accessExpirationMs / 1000;
    }

    public long getRefreshExpirationMs() {
        return refreshExpirationMs;
    }

    private String createToken(Long userId, String username, String type, long expiresInMs) {
        Instant now = Instant.now();
        return Jwts.builder()
            .subject(String.valueOf(userId))
            .claim("username", username)
            .claim("typ", type)
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusMillis(expiresInMs)))
            .signWith(secretKey)
            .compact();
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
            .verifyWith(secretKey)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    private String normalizeSecret(String secret) {
        String value = secret == null || secret.isBlank() ? "poemaster-default-secret-key-change-in-production" : secret;
        if (value.length() >= 32) {
            return value;
        }
        return (value + "-poemaster-jwt-secret-padding-2026").substring(0, 32);
    }
}
