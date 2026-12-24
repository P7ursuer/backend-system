package com.backend.backend_system.common.exception;

import com.backend.backend_system.common.result.ResultCode;
import lombok.Getter;

/**
 * 移动端接口异常：映射为 HTTP 状态码 + {error, code, errorCode} 结构。
 * code 为分段数字错误码（见 ResultCode），errorCode 保留原符号码便于客户端分支。
 */
@Getter
public class AppApiException extends RuntimeException {

    private final int status;
    private final String code;
    private final int bizCode;

    public AppApiException(int status, String message, String code) {
        this(status, message, code, 0);
    }

    public AppApiException(int status, String message, String code, int bizCode) {
        super(message);
        this.status = status;
        this.code = code;
        this.bizCode = bizCode;
    }

    public static AppApiException of(int status, ResultCode resultCode) {
        return new AppApiException(status, resultCode.getMessage(),
                resultCode.name(), resultCode.getCode());
    }
}
