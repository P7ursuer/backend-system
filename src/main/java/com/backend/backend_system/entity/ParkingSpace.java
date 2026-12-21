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
    private Long sensorId;
    private Long cameraId;
    private String occupiedPlate;
    private String remark;
}
