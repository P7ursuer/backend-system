package com.backend.backend_system.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RefundRequest {

    private String orderNo;
    private BigDecimal amount;
    private String reason;
}
