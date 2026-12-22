package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class ParkingLot extends BaseEntity {

    /** 车场编码：移动端/设备对接使用，如 gaoke */
    private String lotCode;

    private String lotName;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private String businessHours;
    private Integer totalSpaces;
    private String contactPhone;
    private String imageUrl;
    private Integer status;
    private String remark;
}
