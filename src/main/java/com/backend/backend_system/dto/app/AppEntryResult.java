package com.backend.backend_system.dto.app;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 移动端：确认入场结果（进出记录 + 停车订单）
 */
@Data
@AllArgsConstructor
public class AppEntryResult {

    private String reservationId;
    private String status;
    private String plateNo;
    private String lotId;
    private String lotName;
    private String spaceNo;
    private String orderNo;
    private String orderStatus;
    private long entranceTime;
}
