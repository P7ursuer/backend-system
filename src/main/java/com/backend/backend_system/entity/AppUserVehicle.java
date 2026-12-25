package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 车主车牌绑定：一个车牌只能绑定一个账号，用于缴费查询与支付的归属校验。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AppUserVehicle extends BaseEntity {

    private Long userId;
    private String plateNo;
    private Integer isDefault;
}
