package com.backend.backend_system.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 车位预约记录
 */
@Data
public class SpaceReservation {

    private String id;
    private Long userId;
    private Long lotId;
    private Long areaId;
    private Long spaceId;
    private String lotName;
    private String floorName;
    private String spaceNo;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private LocalDateTime arrivedAt;
    /** App 确认入场生成的进出记录 */
    private Long entryRecordId;
    private String entryPlateNo;
    private LocalDateTime entryTime;
}
