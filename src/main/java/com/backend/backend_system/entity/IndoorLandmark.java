package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 楼层设施标注：电梯、楼梯、出入口、柱子、POI
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class IndoorLandmark extends BaseEntity {

    private Long areaId;
    private String type;
    private BigDecimal x;
    private BigDecimal y;
    private BigDecimal width;
    private BigDecimal height;
    private String label;
    private Long rev;
    private Integer deleted;
}
