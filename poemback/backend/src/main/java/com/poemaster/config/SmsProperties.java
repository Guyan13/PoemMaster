package com.poemaster.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 短信服务配置属性。
 */
@Data
@Component
@ConfigurationProperties(prefix = "poemaster.sms")
public class SmsProperties {

    /** 是否启用短信服务（开发环境可关闭，走控制台打印） */
    private boolean enabled;

    /** 验证码长度 */
    private int codeLength = 6;

    /** 验证码有效期（秒） */
    private int codeTtlSeconds = 300;

    /** 同一手机号每日发送上限 */
    private int dailyLimit = 10;

    /** 发送间隔（秒） */
    private int sendIntervalSeconds = 60;

    /** 阿里云 AccessKeyId */
    private String accessKeyId = "";

    /** 阿里云 AccessKeySecret */
    private String accessKeySecret = "";

    /** 短信签名 */
    private String signName = "";

    /** 验证码模板编码 */
    private String templateCode = "";
}
