package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class MonthlyCard extends BaseEntity {

    private Long vehicleId;
    private String plateNo;
    private String cardType;
    private String lotIds;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal price;
    private String status;
    /** 自动续费 0关闭 1开启 */
    private Integer autoRenew;
}
