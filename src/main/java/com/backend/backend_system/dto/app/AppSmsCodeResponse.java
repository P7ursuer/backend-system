package com.backend.backend_system.dto.app;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 移动端：短信验证码响应（沙箱通道可返回提示码，生产通道返回空）
 */
@Data
@AllArgsConstructor
public class AppSmsCodeResponse {

    private String code;
    private int expiresInSeconds;
}
