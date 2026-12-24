package com.backend.backend_system.dto.app;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 移动端：账号密码登录
 */
@Data
public class AppPasswordLoginRequest {

    @NotBlank(message = "账号不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}
