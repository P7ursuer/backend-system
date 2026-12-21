package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class PaymentRecord extends BaseEntity {

    private String orderNo;
    private String transactionNo;
    private String channel;
    private BigDecimal amount;
    private String status;
    private LocalDateTime notifyTime;
    private String rawData;
}
