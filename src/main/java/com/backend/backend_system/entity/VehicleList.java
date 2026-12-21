package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class VehicleList extends BaseEntity {

    private String plateNo;
    private String listType;
    private String reason;
    private Integer status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
