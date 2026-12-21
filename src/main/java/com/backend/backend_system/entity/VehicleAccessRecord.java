package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class VehicleAccessRecord extends BaseEntity {

    private Long lotId;
    private String plateNo;
    private String recognizePlate;
    private String entranceExit;
    private Long deviceId;
    private LocalDateTime passTime;
    private String imageUrl;
    private Integer isManual;
}
