package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ParkingArea extends BaseEntity {

    private Long lotId;
    private String areaName;
    private String areaCode;
    private String floorNo;
    private String imageUrl;
    private String mapUrl;
    private Integer sort;
    private String remark;
}
