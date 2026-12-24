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
    /** 面向 App 的价格说明 */
    private String priceDescription;
    /** 面向 App 的标签，竖线分隔 */
    private String tags;
    /** 室外导航终点入口名称 */
    private String entranceName;
    /** 到达电子围栏半径（米） */
    private Integer geoFenceMeters;
    /** 入口楼层（对应 area_code） */
    private String entryFloorId;
    /** 是否已配置室内导航 */
    private Integer navEnabled;
    /** 配置版本号 */
    private Long rev;
    private Integer deleted;
    private Integer status;
    private String remark;
}
