package com.poemaster.service.auth;

/**
 * 短信服务接口。
 */
public interface SmsService {

    /**
     * 向指定手机号发送验证码。
     *
     * @param phone 手机号
     */
    void sendVerificationCode(String phone);

    /**
     * 校验验证码。
     *
     * @param phone 手机号
     * @param code  验证码
     * @return 是否校验通过
     */
    boolean verifyCode(String phone, String code);
}
