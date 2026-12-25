package com.backend.backend_system.dto.app;

import java.math.BigDecimal;

/**
 * App：车辆当前在场信息（反向寻车 / 出场前查费）
 */
public record AppCurrentParkingDto(
        boolean parked,
        String orderNo,
        String plateNo,
        String lotId,
        String lotName,
        String floorId,
        String floorName,
        String spotId,
        String spotNo,
        Long entranceTime,
        long parkingMinutes,
        BigDecimal feeAmount,
        BigDecimal paidAmount,
        String payStatus) {
}
