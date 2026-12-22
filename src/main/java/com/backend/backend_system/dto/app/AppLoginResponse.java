package com.backend.backend_system.dto.app;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 移动端：登录结果
 */
@Data
@AllArgsConstructor
public class AppLoginResponse {

    private String token;
    private AppUserDto user;
}
