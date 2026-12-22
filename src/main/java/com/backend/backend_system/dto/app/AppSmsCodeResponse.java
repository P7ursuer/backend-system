package com.backend.backend_system.dto.app;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 移动端：短信验证码响应（演示环境直接下发固定验证码）
 */
@Data
@AllArgsConstructor
public class AppSmsCodeResponse {

    private String code;
    private int expiresInSeconds;
}
