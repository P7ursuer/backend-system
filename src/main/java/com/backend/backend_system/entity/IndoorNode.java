package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 室内路网节点：CORRIDOR 通道 / SPOT 车位停靠点 / ENTRANCE 入口 / EXIT 出口 / ELEVATOR / STAIRS / POI
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class IndoorNode extends BaseEntity {

    private Long areaId;
    private String nodeCode;
    private String nodeType;
    private BigDecimal x;
    private BigDecimal y;
    /** SPOT 类型时关联的车位主键 */
    private Long spaceId;
    private String label;
    private Long rev;
    private Integer deleted;
}
