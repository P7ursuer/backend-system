package com.backend.backend_system.dto.app;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 移动端：请求短信验证码
 */
@Data
public class AppSmsCodeRequest {

    @NotBlank(message = "手机号不能为空")
    private String phone;
}
