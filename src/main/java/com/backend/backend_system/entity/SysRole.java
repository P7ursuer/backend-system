package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class SysRole extends BaseEntity {

    private String roleName;
    private String roleKey;
    private Integer sort;
    private Integer status;
    private Integer dataScope;
    private String remark;
    private Integer deleted;

    /** 关联菜单ID（非数据库字段，仅用于传输） */
    private List<Long> menuIds;
}
