package com.backend.backend_system.dto.app;

import java.math.BigDecimal;

/**
 * App：发票申请记录
 */
public record AppInvoiceDto(
        Long id,
        String orderNo,
        String plateNo,
        BigDecimal amount,
        String titleType,
        String titleName,
        String taxNo,
        String email,
        String status,
        String remark,
        Long createTime) {
}
