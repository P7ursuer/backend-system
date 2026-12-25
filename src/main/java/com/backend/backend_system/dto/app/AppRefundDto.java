package com.backend.backend_system.dto.app;

import java.math.BigDecimal;

/**
 * App：退款申请记录
 */
public record AppRefundDto(
        String orderNo,
        String refundNo,
        BigDecimal amount,
        String reason,
        String status,
        String remark,
        Long createTime) {
}
