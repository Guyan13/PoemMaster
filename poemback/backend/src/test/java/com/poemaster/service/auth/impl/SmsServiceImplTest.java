package com.poemaster.service.auth.impl;

import com.poemaster.config.SmsProperties;
import com.poemaster.exception.BusinessException;
import com.poemaster.util.RedisCacheHelper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmsServiceImplTest {

    @Mock
    private RedisCacheHelper redisCacheHelper;
    @Mock
    private SmsProperties smsProperties;

    @InjectMocks
    private SmsServiceImpl smsService;

    @Test
    void sendVerificationCode_success() {
        when(smsProperties.getCodeLength()).thenReturn(6);
        when(smsProperties.getCodeTtlSeconds()).thenReturn(300);
        when(smsProperties.getDailyLimit()).thenReturn(10);
        when(smsProperties.isEnabled()).thenReturn(false);
        when(redisCacheHelper.hasKey(any())).thenReturn(false);
        when(redisCacheHelper.get(any())).thenReturn(null);

        smsService.sendVerificationCode("13800138000");

        verify(redisCacheHelper).set(any(), any(), eq(300L), eq(TimeUnit.SECONDS));
    }

    @Test
    void sendVerificationCode_tooFrequent_throws() {
        when(redisCacheHelper.hasKey(any())).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> smsService.sendVerificationCode("13800138000"));
        assertEquals(429, ex.getCode());
    }

    @Test
    void sendVerificationCode_dailyLimit_throws() {
        when(smsProperties.getDailyLimit()).thenReturn(1);
        when(redisCacheHelper.hasKey(any())).thenReturn(false);
        when(redisCacheHelper.get(any())).thenReturn("1");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> smsService.sendVerificationCode("13800138000"));
        assertEquals(429, ex.getCode());
    }

    @Test
    void verifyCode_success() {
        when(redisCacheHelper.get("poem:sms:code:13800138000")).thenReturn("123456");

        boolean result = smsService.verifyCode("13800138000", "123456");

        assertTrue(result);
        verify(redisCacheHelper).delete("poem:sms:code:13800138000");
    }

    @Test
    void verifyCode_wrong_returnsFalse() {
        when(redisCacheHelper.get("poem:sms:code:13800138000")).thenReturn("123456");

        boolean result = smsService.verifyCode("13800138000", "000000");

        assertFalse(result);
        verify(redisCacheHelper, never()).delete(any());
    }

    @Test
    void verifyCode_expired_returnsFalse() {
        when(redisCacheHelper.get("poem:sms:code:13800138000")).thenReturn(null);

        boolean result = smsService.verifyCode("13800138000", "123456");

        assertFalse(result);
    }
}
