package com.backend.backend_system.dto.app;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 移动端：车主信息
 */
@Data
@AllArgsConstructor
public class AppUserDto {

    private String username;
    private String phone;
    private String nickname;
    private String method;
    private long loginAt;
}
