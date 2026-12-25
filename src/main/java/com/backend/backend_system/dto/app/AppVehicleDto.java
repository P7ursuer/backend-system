package com.backend.backend_system.dto.app;

/**
 * App 车主绑定车牌
 */
public record AppVehicleDto(Long id, String plateNo, boolean isDefault) {
}
