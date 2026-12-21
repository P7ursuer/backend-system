package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class FeeRule extends BaseEntity {

    private Long lotId;
    private String vehicleCategory;
    private String ruleName;
    private Integer freeMinutes;
    private Integer firstPeriodMinutes;
    private BigDecimal firstPeriodPrice;
    private Integer unitPeriodMinutes;
    private BigDecimal unitPeriodPrice;
    private BigDecimal dailyCap;
    private String nightStart;
    private String nightEnd;
    private BigDecimal nightUnitPrice;
    private Integer status;
    private String remark;
}
