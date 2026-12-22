package com.backend.backend_system.common.exception;

import lombok.Getter;

/**
 * 移动端接口异常：直接映射为 HTTP 状态码 + {error, code} 结构
 */
@Getter
public class AppApiException extends RuntimeException {

    private final int status;
    private final String code;

    public AppApiException(int status, String message, String code) {
        super(message);
        this.status = status;
        this.code = code;
    }
}
