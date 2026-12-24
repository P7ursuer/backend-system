package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 室内有向路网边：单向通行时只存一个方向
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class IndoorEdge extends BaseEntity {

    private Long areaId;
    private Long fromNodeId;
    private Long toNodeId;
    /** 为空时按节点坐标计算 */
    private BigDecimal distanceM;
    private Long rev;
    private Integer deleted;
}
