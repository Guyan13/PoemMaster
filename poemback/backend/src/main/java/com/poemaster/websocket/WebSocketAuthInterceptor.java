package com.poemaster.websocket;

import com.poemaster.util.JwtUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * WebSocket 握手拦截器。
 * 在 STOMP 连接建立前，从 URL query parameter 提取 access_token 并校验 JWT，
 * 将解析出的 userId 作为 Principal 属性存入 attributes，供后续订阅鉴权使用。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketAuthInterceptor implements HandshakeInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public boolean beforeHandshake(@NonNull ServerHttpRequest request, @NonNull ServerHttpResponse response,
                                    @NonNull WebSocketHandler wsHandler, @NonNull Map<String, Object> attributes) {
        if (request instanceof ServletServerHttpRequest servletRequest) {
            String token = servletRequest.getServletRequest().getParameter("access_token");
            if (token != null && jwtUtil.validateToken(token) && jwtUtil.isAccessToken(token)) {
                Long userId = jwtUtil.getUserId(token);
                attributes.put("userId", userId);
                log.debug("WebSocket 握手鉴权通过，userId={}", userId);
                return true;
            }
        }
        // 未提供有效 Token 时，仍允许握手（匿名连接），但订阅受保护 Topic 时会被二次拦截
        log.warn("WebSocket 握手未提供有效 access_token");
        return true;
    }

    @Override
    public void afterHandshake(@NonNull ServerHttpRequest request, @NonNull ServerHttpResponse response,
                                @NonNull WebSocketHandler wsHandler, @Nullable Exception exception) {
        // 无需处理
    }
}
