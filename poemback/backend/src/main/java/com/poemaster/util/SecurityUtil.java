package com.poemaster.util;

import com.poemaster.security.SecurityUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 安全工具类。
 * 统一从 SecurityContext 获取当前登录用户ID。
 */
public class SecurityUtil {

    private SecurityUtil() {
    }

    public static Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof SecurityUserDetails details) {
            return details.getId();
        }
        return null;
    }

    public static Long getCurrentUserIdOrThrow() {
        Long userId = getCurrentUserId();
        if (userId == null) {
            throw new com.poemaster.exception.BusinessException(401, "用户未登录");
        }
        return userId;
    }
}
