package com.backend.backend_system.controller;

import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.dto.PaymentCallbackRequest;
import com.backend.backend_system.entity.VehicleAccessRecord;
import com.backend.backend_system.service.OpenApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 开放接口（供场端设备、前端小程序/APP、第三方系统调用），免登录
 */
@RestController
@RequestMapping("/api/open")
@RequiredArgsConstructor
public class OpenApiController {

    private final OpenApiService openApiService;

    @PostMapping("/device/heartbeat")
    public Result<Void> deviceHeartbeat(@RequestParam Long deviceId, @RequestParam String status) {
        openApiService.deviceHeartbeat(deviceId, status);
        return Result.ok();
    }

    @PostMapping("/access")
    public Result<Void> reportAccess(@RequestBody VehicleAccessRecord record) {
        openApiService.reportAccess(record);
        return Result.ok();
    }

    @PostMapping("/space/status")
    public Result<Void> reportSpaceStatus(@RequestParam Long spaceId,
                                          @RequestParam String status,
                                          @RequestParam(required = false) String occupiedPlate) {
        openApiService.reportSpaceStatus(spaceId, status, occupiedPlate);
        return Result.ok();
    }

    @PostMapping("/payment/callback")
    public Result<Void> paymentCallback(@RequestBody PaymentCallbackRequest request) {
        openApiService.paymentCallback(request);
        return Result.ok();
    }

    @GetMapping("/available/{lotId}")
    public Result<Map<String, Object>> available(@PathVariable Long lotId) {
        return Result.ok(openApiService.available(lotId));
    }
}
