package com.backend.backend_system.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 移动端车主账号（与后台管理员 sys_user 分离）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AppUser extends BaseEntity {

    /** 账号密码注册的登录账号 */
    private String username;

    /** BCrypt 密码哈希，永不下发给前端 */
    @JsonIgnore
    private String password;

    private String phone;
    private String nickname;
    private String loginMethod;
    private Integer status;
    private LocalDateTime lastLoginTime;

    /** 展示用：预约总数与进行中预约数（不入库） */
    private Integer reservationCount;
    private Integer activeReservationCount;
}
