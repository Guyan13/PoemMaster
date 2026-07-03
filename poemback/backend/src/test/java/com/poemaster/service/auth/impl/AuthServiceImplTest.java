package com.poemaster.service.auth.impl;

import com.poemaster.dto.auth.LoginRequest;
import com.poemaster.dto.auth.LoginResponse;
import com.poemaster.dto.auth.RegisterRequest;
import com.poemaster.dto.auth.SmsLoginRequest;
import com.poemaster.entity.user.User;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.auth.SmsService;
import com.poemaster.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserMapper userMapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private SmsService smsService;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void register_success() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("poet001");
        request.setPassword("123456");
        request.setNickname("诗词小达人");

        when(userMapper.selectOne(any())).thenReturn(null);
        when(passwordEncoder.encode("123456")).thenReturn("hashed");
        when(jwtUtil.generateAccessToken(any(), any())).thenReturn("access_token");
        when(jwtUtil.generateRefreshToken(any())).thenReturn("refresh_token");
        when(jwtUtil.parseToken(any())).thenReturn(
                io.jsonwebtoken.Jwts.claims().subject("1").expiration(new java.util.Date(System.currentTimeMillis() + 86400000)).build()
        );

        LoginResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("access_token", response.getAccessToken());
        verify(userMapper).insert(any(User.class));
    }

    @Test
    void register_duplicateUsername_throws() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("poet001");

        when(userMapper.selectOne(any())).thenReturn(new User());

        assertThrows(BusinessException.class, () -> authService.register(request));
    }

    @Test
    void login_success() {
        LoginRequest request = new LoginRequest();
        request.setUsername("poet001");
        request.setPassword("123456");

        User user = new User();
        user.setId(1L);
        user.setUsername("poet001");
        user.setStatus(1);

        when(userMapper.selectOne(any())).thenReturn(user);
        when(passwordEncoder.matches(eq("123456"), any())).thenReturn(true);
        when(jwtUtil.generateAccessToken(any(), any())).thenReturn("access_token");
        when(jwtUtil.generateRefreshToken(any())).thenReturn("refresh_token");
        when(jwtUtil.parseToken(any())).thenReturn(
                io.jsonwebtoken.Jwts.claims().subject("1").expiration(new java.util.Date(System.currentTimeMillis() + 86400000)).build()
        );

        LoginResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("access_token", response.getAccessToken());
    }

    @Test
    void login_wrongPassword_throws() {
        LoginRequest request = new LoginRequest();
        request.setUsername("poet001");
        request.setPassword("wrong");

        User user = new User();
        user.setUsername("poet001");

        when(userMapper.selectOne(any())).thenReturn(user);
        when(passwordEncoder.matches(eq("wrong"), any())).thenReturn(false);

        assertThrows(BusinessException.class, () -> authService.login(request));
    }

    @Test
    void loginBySms_success_existingUser() {
        SmsLoginRequest request = new SmsLoginRequest();
        request.setPhone("13800138000");
        request.setCode("123456");

        User user = new User();
        user.setId(1L);
        user.setPhone("13800138000");
        user.setStatus(1);

        when(smsService.verifyCode("13800138000", "123456")).thenReturn(true);
        when(userMapper.selectOne(any())).thenReturn(user);
        when(jwtUtil.generateAccessToken(any(), any())).thenReturn("access_token");
        when(jwtUtil.generateRefreshToken(any())).thenReturn("refresh_token");
        when(jwtUtil.parseToken(any())).thenReturn(
                io.jsonwebtoken.Jwts.claims().subject("1").expiration(new java.util.Date(System.currentTimeMillis() + 86400000)).build()
        );

        LoginResponse response = authService.loginBySms(request);

        assertNotNull(response);
        assertEquals("access_token", response.getAccessToken());
    }

    @Test
    void loginBySms_success_autoRegister() {
        SmsLoginRequest request = new SmsLoginRequest();
        request.setPhone("13800138001");
        request.setCode("123456");

        when(smsService.verifyCode("13800138001", "123456")).thenReturn(true);
        when(userMapper.selectOne(any())).thenReturn(null);
        when(passwordEncoder.encode(any())).thenReturn("hashed");
        when(jwtUtil.generateAccessToken(any(), any())).thenReturn("access_token");
        when(jwtUtil.generateRefreshToken(any())).thenReturn("refresh_token");
        when(jwtUtil.parseToken(any())).thenReturn(
                io.jsonwebtoken.Jwts.claims().subject("1").expiration(new java.util.Date(System.currentTimeMillis() + 86400000)).build()
        );

        LoginResponse response = authService.loginBySms(request);

        assertNotNull(response);
        verify(userMapper).insert(any(User.class));
    }

    @Test
    void loginBySms_wrongCode_throws() {
        SmsLoginRequest request = new SmsLoginRequest();
        request.setPhone("13800138000");
        request.setCode("000000");

        when(smsService.verifyCode("13800138000", "000000")).thenReturn(false);

        assertThrows(BusinessException.class, () -> authService.loginBySms(request));
    }
}
