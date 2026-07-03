package com.poemaster.controller.auth;

import com.poemaster.dto.Result;
import com.poemaster.dto.auth.LoginRequest;
import com.poemaster.dto.auth.LoginResponse;
import com.poemaster.dto.auth.RegisterRequest;
import com.poemaster.dto.auth.SmsLoginRequest;
import com.poemaster.service.auth.AuthService;
import com.poemaster.util.JwtUtil;
import com.poemaster.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

/**
 * 认证控制器。
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public Result<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        return Result.success(authService.register(request));
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @PostMapping("/sms-login")
    public Result<LoginResponse> loginBySms(@Valid @RequestBody SmsLoginRequest request) {
        return Result.success(authService.loginBySms(request));
    }

    @PostMapping("/refresh")
    public Result<LoginResponse> refresh(@RequestHeader("X-Refresh-Token") String refreshToken) {
        return Result.success(authService.refreshToken(refreshToken));
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        authService.logout(userId);
        return Result.success(null);
    }

    @PostMapping("/verify")
    public Result<Map<String, Object>> verifyToken() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(Map.of(
            "valid", true,
            "userId", userId
        ));
    }

    @GetMapping("/captcha")
    public Result<Map<String, Object>> getCaptcha() {
        String captchaId = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return Result.success(Map.of(
            "captchaId", captchaId,
            "captchaImage", ""
        ));
    }

    @PostMapping("/reset-password")
    public Result<Void> resetPassword(@RequestBody Map<String, Object> body) {
        String phone = String.valueOf(body.get("phone"));
        String captcha = String.valueOf(body.get("captcha"));
        String password = String.valueOf(body.get("password"));
        authService.resetPassword(phone, captcha, password);
        return Result.success(null);
    }
}
