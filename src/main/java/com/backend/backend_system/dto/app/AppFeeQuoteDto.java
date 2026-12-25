package com.backend.backend_system.dto.app;

import java.math.BigDecimal;

/**
 * App：出场前费用试算（预缴）
 */
public record AppFeeQuoteDto(
        String orderNo,
        String plateNo,
        String lotName,
        Long entranceTime,
        long parkingMinutes,
        BigDecimal feeAmount,
        boolean monthlyCard,
        boolean prepaid,
        BigDecimal paidAmount) {
}
