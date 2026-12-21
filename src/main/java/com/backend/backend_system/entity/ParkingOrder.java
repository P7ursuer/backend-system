package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class ParkingOrder extends BaseEntity {

    private String orderNo;
    private Long lotId;
    private String plateNo;
    private Long vehicleId;
    private LocalDateTime entranceTime;
    private LocalDateTime exitTime;
    private Integer parkingMinutes;
    private BigDecimal feeAmount;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
    private String payStatus;
    private String payChannel;
    private LocalDateTime payTime;
    private Long exitDeviceId;
    private Long entranceRecordId;
    private String remark;
}
