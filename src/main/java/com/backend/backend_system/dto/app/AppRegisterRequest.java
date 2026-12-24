package com.backend.backend_system.dto.app;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 移动端：账号密码注册
 */
@Data
public class AppRegisterRequest {

    @NotBlank(message = "账号不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    @NotBlank(message = "图形验证码不能为空")
    private String captchaCode;

    @NotBlank(message = "验证码标识不能为空")
    private String captchaKey;

    /** 是否已勾选《用户协议》与《隐私政策》 */
    private Boolean agreed;
}
