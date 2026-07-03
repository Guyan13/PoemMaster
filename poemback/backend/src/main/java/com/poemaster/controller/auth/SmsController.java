package com.poemaster.controller.auth;

import com.poemaster.dto.Result;
import com.poemaster.dto.auth.SmsCodeRequest;
import com.poemaster.service.auth.SmsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 短信验证码控制器。
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class SmsController {

    private final SmsService smsService;

    @PostMapping("/sms-code")
    public Result<Void> sendSmsCode(@Valid @RequestBody SmsCodeRequest request) {
        smsService.sendVerificationCode(request.getPhone());
        return Result.success(null);
    }
}
