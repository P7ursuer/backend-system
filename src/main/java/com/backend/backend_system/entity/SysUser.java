package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class SysUser extends BaseEntity {

    private String username;
    private String password;
    private String realName;
    private String phone;
    private String email;
    private String avatar;
    private Integer status;
    private String remark;
    private String createBy;
    private Integer deleted;

    /** 关联角色ID（非数据库字段，仅用于传输） */
    private List<Long> roleIds;

    /** 关联角色名（非数据库字段，仅用于展示） */
    private List<String> roleNames;
}
