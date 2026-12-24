package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 室内蓝牙信标台账（iBeacon）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Beacon extends BaseEntity {

    private Long areaId;
    private String uuid;
    private Integer major;
    private Integer minor;
    private BigDecimal x;
    private BigDecimal y;
    private Integer txPower;
    private BigDecimal installHeight;
    private Integer battery;
    private String status;
    private LocalDateTime lastSeenTime;
    private Long rev;
    private Integer deleted;

    /** 展示用：所属楼层与车场（不入库） */
    private String areaName;
    private String lotName;
    private Long lotId;
}
