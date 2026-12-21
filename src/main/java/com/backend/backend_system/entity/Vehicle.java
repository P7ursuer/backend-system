package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Vehicle extends BaseEntity {

    private String plateNo;
    private String vehicleCategory;
    private String vehicleBrand;
    private String vehicleColor;
    private String ownerName;
    private String ownerPhone;
    private Integer status;
    private String remark;
}
