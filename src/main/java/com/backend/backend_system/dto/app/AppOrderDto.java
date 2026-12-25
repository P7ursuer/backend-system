package com.backend.backend_system.dto.app;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 移动端：停车订单（缴费页）
 */
@Data
@AllArgsConstructor
public class AppOrderDto {

    private String orderNo;
    private String lotId;
    private String lotName;
    private String plateNo;
    private long entranceTime;
    private Long exitTime;
    private int parkingMinutes;
    private BigDecimal feeAmount;
    /** 后台减免金额 */
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
    private String payStatus;
    private String payChannel;
    private Long payTime;
    /** 是否已出场结算，只有已结算订单可支付 */
    private boolean settled;
}
