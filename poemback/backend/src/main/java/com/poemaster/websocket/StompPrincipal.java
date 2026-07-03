package com.poemaster.websocket;

import java.security.Principal;

/**
 * STOMP 用户 Principal，封装 WebSocket 连接中的用户身份信息。
 */
public record StompPrincipal(Long userId, String name) implements Principal {

    @Override
    public String getName() {
        return name;
    }
}
