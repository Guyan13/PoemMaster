package com.poemaster.service.auth.impl;

import com.poemaster.config.SmsProperties;
import com.poemaster.exception.BusinessException;
import com.poemaster.service.auth.SmsService;
import com.poemaster.util.RedisCacheHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * 短信服务实现。
 * <p>开发环境（enabled=false）下验证码直接输出到日志，不调用真实短信网关。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SmsServiceImpl implements SmsService {

    private static final String KEY_PREFIX_CODE = "poem:sms:code:";
    private static final String KEY_PREFIX_LIMIT = "poem:sms:limit:";

    private final RedisCacheHelper redisCacheHelper;
    private final SmsProperties smsProperties;

    @Override
    public void sendVerificationCode(String phone) {
        String limitKey = KEY_PREFIX_LIMIT + phone;
        String codeKey = KEY_PREFIX_CODE + phone;

        // 1. 检查发送间隔
        if (redisCacheHelper.hasKey(codeKey)) {
            throw new BusinessException(429, "发送过于频繁，请稍后再试");
        }

        // 2. 检查每日上限
        String dailyCountStr = redisCacheHelper.get(limitKey);
        int dailyCount = dailyCountStr == null ? 0 : Integer.parseInt(dailyCountStr);
        if (dailyCount >= smsProperties.getDailyLimit()) {
            throw new BusinessException(429, "今日发送次数已达上限");
        }

        // 3. 生成验证码
        String code = generateCode();

        // 4. 存入 Redis
        redisCacheHelper.set(codeKey, code, smsProperties.getCodeTtlSeconds(), TimeUnit.SECONDS);
        redisCacheHelper.set(limitKey, String.valueOf(dailyCount + 1), getSecondsUntilMidnight(), TimeUnit.SECONDS);

        // 5. 发送（或模拟）
        if (smsProperties.isEnabled()) {
            doSendSms(phone, code);
        } else {
            log.info("[SMS-MOCK] 向 {} 发送验证码: {}", phone, code);
        }
    }

    @Override
    public boolean verifyCode(String phone, String code) {
        String codeKey = KEY_PREFIX_CODE + phone;
        String cached = redisCacheHelper.get(codeKey);
        if (cached == null) {
            return false;
        }
        boolean match = cached.equals(code);
        if (match) {
            redisCacheHelper.delete(codeKey);
        }
        return match;
    }

    private String generateCode() {
        int length = smsProperties.getCodeLength();
        int min = (int) Math.pow(10, length - 1);
        int max = (int) Math.pow(10, length) - 1;
        return String.valueOf(ThreadLocalRandom.current().nextInt(min, max + 1));
    }

    private long getSecondsUntilMidnight() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        java.time.LocalDateTime midnight = now.toLocalDate().plusDays(1).atStartOfDay();
        return java.time.Duration.between(now, midnight).getSeconds();
    }

    /**
     * 发送短信验证码。
     * 当前为开发模式，验证码通过日志输出。
     * 生产环境需：
     * 1. pom.xml 引入阿里云 dysmsapi 依赖
     * 2. application-prod.yml 中配置 sms.enabled=true 及 accessKey/secret
     * 3. 在下方实现阿里云 SMS SDK 调用
     */
    private void doSendSms(String phone, String code) {
        log.info("[SMS-DEV] 向 {} 发送验证码: {}", phone, code);
    }
}
