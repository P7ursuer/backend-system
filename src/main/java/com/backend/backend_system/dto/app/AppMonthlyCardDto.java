package com.backend.backend_system.dto.app;

import java.math.BigDecimal;

/**
 * App：我的月卡
 */
public record AppMonthlyCardDto(
        Long id,
        String plateNo,
        String cardType,
        String lotIds,
        Long startTime,
        Long endTime,
        BigDecimal price,
        String status,
        boolean autoRenew,
        Integer daysLeft) {
}
