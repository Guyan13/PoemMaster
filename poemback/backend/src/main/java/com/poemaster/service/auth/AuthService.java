package com.poemaster.service.auth;

import com.poemaster.dto.auth.LoginRequest;
import com.poemaster.dto.auth.LoginResponse;
import com.poemaster.dto.auth.RegisterRequest;
import com.poemaster.dto.auth.SmsLoginRequest;

/**
 * 认证服务接口。
 */
public interface AuthService {

    LoginResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    LoginResponse loginBySms(SmsLoginRequest request);

    LoginResponse refreshToken(String refreshToken);

    void logout(Long userId);

    void resetPassword(String phone, String captcha, String newPassword);
}
