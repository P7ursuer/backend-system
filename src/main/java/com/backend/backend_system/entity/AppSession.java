package com.backend.backend_system.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 移动端登录会话（Bearer Token）
 */
@Data
public class AppSession {

    private String token;
    private Long userId;
    private LocalDateTime expiresAt;
    private LocalDateTime createTime;
}
