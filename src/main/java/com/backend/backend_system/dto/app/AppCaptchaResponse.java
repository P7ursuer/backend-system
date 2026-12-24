package com.backend.backend_system.dto.app;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 移动端：图形验证码（PNG Base64，一次性校验）
 */
@Data
@AllArgsConstructor
public class AppCaptchaResponse {

    /** 本次验证码标识，注册时原样回传 */
    private String captchaKey;

    /** data:image/png;base64,... */
    private String image;

    private int expiresInSeconds;
}
