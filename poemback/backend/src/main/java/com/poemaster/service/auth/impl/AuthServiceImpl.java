package com.poemaster.service.auth.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.auth.LoginRequest;
import com.poemaster.dto.auth.LoginResponse;
import com.poemaster.dto.auth.RegisterRequest;
import com.poemaster.dto.auth.SmsLoginRequest;
import com.poemaster.entity.user.User;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.auth.AuthService;
import com.poemaster.service.auth.SmsService;
import com.poemaster.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 认证服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final SmsService smsService;

    @Override
    public LoginResponse register(RegisterRequest request) {
        // P0阶段简化：跳过验证码校验（后续接入Redis验证码存储后补充）
        // 查重：用户名
        User exist = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, request.getUsername())
                        .eq(User::getDeleted, 0));
        if (exist != null) {
            throw new BusinessException("用户名已存在");
        }
        // 查重：手机号（如有）
        if (request.getPhone() != null) {
            exist = userMapper.selectOne(
                    new LambdaQueryWrapper<User>()
                            .eq(User::getPhone, request.getPhone())
                            .eq(User::getDeleted, 0));
            if (exist != null) {
                throw new BusinessException("手机号已被注册");
            }
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setNickname(request.getNickname());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setStatus(1);
        user.setLevel(0);
        user.setLevelType("professional");
        user.setProfessionalLevel(0);
        user.setInternationalLevel(0);
        user.setTotalPoints(0);
        userMapper.insert(user);

        return buildLoginResponse(user);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, request.getUsername())
                        .eq(User::getDeleted, 0));
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用");
        }
        return buildLoginResponse(user);
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) {
        if (!jwtUtil.validateToken(refreshToken) || !jwtUtil.isRefreshToken(refreshToken)) {
            throw new BusinessException(401, "Refresh Token 无效或已过期");
        }
        Long userId = jwtUtil.getUserId(refreshToken);
        User user = userMapper.selectById(userId);
        if (user == null || user.getDeleted() == 1 || user.getStatus() != 1) {
            throw new BusinessException(401, "用户状态异常");
        }
        return buildLoginResponse(user);
    }

    @Override
    public LoginResponse loginBySms(SmsLoginRequest request) {
        if (!smsService.verifyCode(request.getPhone(), request.getCode())) {
            throw new BusinessException(1001, "验证码错误或已过期");
        }

        User user = userMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                        .eq(User::getPhone, request.getPhone())
                        .eq(User::getDeleted, 0));

        if (user == null) {
            // 自动注册：手机号未注册用户
            user = new User();
            user.setUsername("u" + request.getPhone());
            user.setNickname("诗词用户" + request.getPhone().substring(7));
            user.setPasswordHash(passwordEncoder.encode(java.util.UUID.randomUUID().toString()));
            user.setPhone(request.getPhone());
            user.setStatus(1);
            user.setLevel(1);
            user.setLevelType("professional");
            user.setProfessionalLevel(1);
            user.setInternationalLevel(1);
            user.setTotalPoints(0);
            userMapper.insert(user);
        }

        if (user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用");
        }

        return buildLoginResponse(user);
    }

    @Override
    public void logout(Long userId) {
        // P0阶段简化：无状态JWT，客户端丢弃Token即可
        // P1阶段接入Redis Token黑名单实现服务端登出
        log.info("用户登出: userId={}", userId);
    }

    @Override
    public void resetPassword(String phone, String captcha, String newPassword) {
        // P0阶段简化：跳过验证码校验
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getPhone, phone)
                        .eq(User::getDeleted, 0));
        if (user == null) {
            throw new BusinessException("手机号未注册");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
    }

    private LoginResponse buildLoginResponse(User user) {
        LoginResponse response = new LoginResponse();
        response.setAccessToken(jwtUtil.generateAccessToken(user.getId(), user.getUsername()));
        response.setRefreshToken(jwtUtil.generateRefreshToken(user.getId()));
        response.setExpiresIn(jwtUtil.parseToken(response.getAccessToken()).getExpiration().getTime());

        LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setNickname(user.getNickname());
        userInfo.setAvatarUrl(user.getAvatarUrl());
        userInfo.setLevel(user.getLevel());
        userInfo.setTotalPoints(user.getTotalPoints());
        response.setUser(userInfo);

        return response;
    }
}
