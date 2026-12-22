package com.backend.backend_system.dto.app;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 移动端：手机号/微信登录
 */
@Data
public class AppLoginRequest {

    @NotBlank(message = "手机号不能为空")
    private String phone;

    @NotBlank(message = "验证码不能为空")
    private String code;

    /** PHONE / WECHAT */
    private String method;
}
