package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class FeeRuleTemplate extends BaseEntity {

    private String templateName;
    private String templateContent;
    private String remark;
}
