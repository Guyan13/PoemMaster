package com.poemaster.exception;

import lombok.Getter;

/**
 * 业务异常。
 * 用于区分系统异常与可预期的业务错误（如用户名已存在、密码错误等）。
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = 400;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
