package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class ParkingSpace extends BaseEntity {

    private Long lotId;
    private Long areaId;
    private String spaceNo;
    private String spaceType;
    private String status;
    private BigDecimal xCoordinate;
    private BigDecimal yCoordinate;
    /** 车位图元宽高（米） */
    private BigDecimal width;
    private BigDecimal height;
    private Integer nearElevator;
    private String positionDesc;
    /** 绑定的路网节点编码 */
    private String nodeCode;
    private Long sensorId;
    private Long cameraId;
    private String occupiedPlate;
    private Long rev;
    private Integer deleted;
    private String remark;
}
