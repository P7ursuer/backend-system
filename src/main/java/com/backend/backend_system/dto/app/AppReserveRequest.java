package com.backend.backend_system.dto.app;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 移动端：车位预约请求（id 均为对外编码，如 gaoke / B1 / gaoke_B1_A01）
 */
@Data
public class AppReserveRequest {

    @NotBlank(message = "停车场不能为空")
    private String lotId;

    @NotBlank(message = "楼层不能为空")
    private String floorId;

    @NotBlank(message = "车位不能为空")
    private String spotId;
}
