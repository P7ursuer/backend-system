package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class RefundRecord extends BaseEntity {

    private String orderNo;
    private String refundNo;
    private BigDecimal amount;
    private String reason;
    private String status;
    private String applyBy;
    private String approveBy;
    private LocalDateTime approveTime;
    private String remark;
}
