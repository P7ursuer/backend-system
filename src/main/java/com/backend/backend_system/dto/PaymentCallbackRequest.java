package com.backend.backend_system.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentCallbackRequest {

    private String orderNo;
    private String channel;
    private String transactionNo;
    private BigDecimal amount;
}
