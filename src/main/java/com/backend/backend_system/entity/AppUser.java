package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 移动端车主账号（与后台管理员 sys_user 分离）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AppUser extends BaseEntity {

    private String phone;
    private String nickname;
    private String loginMethod;
    private Integer status;
}
