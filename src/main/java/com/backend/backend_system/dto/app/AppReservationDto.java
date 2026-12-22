package com.backend.backend_system.dto.app;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 移动端：预约记录
 */
@Data
@AllArgsConstructor
public class AppReservationDto {

    private String id;
    private String lotId;
    private String lotName;
    private String floorId;
    private String floorName;
    private String spotId;
    private String spotCode;
    private long createdAt;
    private long expiresAt;
    private String status;
}
