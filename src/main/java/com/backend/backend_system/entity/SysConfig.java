package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class SysConfig extends BaseEntity {

    private String configName;
    private String configKey;
    private String configValue;
    private String remark;
}
