package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class SysDictType extends BaseEntity {

    private String dictName;
    private String dictType;
    private Integer status;
    private String remark;
}
