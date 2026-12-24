package com.backend.backend_system.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端车位预约视图
 */
@Data
public class AdminReservationDto {

    private String id;
    private Long userId;
    private String phone;
    private String nickname;
    private Long lotId;
    private String lotName;
    private Long areaId;
    private String floorName;
    private Long spaceId;
    private String spaceNo;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private LocalDateTime arrivedAt;
}
