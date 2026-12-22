package com.backend.backend_system.controller;

import com.backend.backend_system.dto.app.*;
import com.backend.backend_system.service.AppMobileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 移动端（Android 泊车通）接口。
 *
 * 与后台管理接口不同，这里直接返回业务 JSON（不包 Result），并统一使用
 * {error, code} 作为错误结构，便于客户端解析。
 */
@RestController
@RequestMapping("/api/app")
@RequiredArgsConstructor
public class AppMobileController {

    private final AppMobileService appMobileService;

    @PostMapping("/auth/sms-code")
    public AppSmsCodeResponse smsCode(@Valid @RequestBody AppSmsCodeRequest request) {
        return appMobileService.issueSmsCode(request.getPhone());
    }

    @PostMapping("/auth/login")
    public AppLoginResponse login(@Valid @RequestBody AppLoginRequest request) {
        return appMobileService.login(request);
    }

    @PostMapping("/auth/logout")
    public void logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        appMobileService.logout(authorization);
    }

    /** 车场、楼层、车位状态与我的预约一次性下发 */
    @GetMapping("/snapshot")
    public AppSnapshotResponse snapshot(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        return appMobileService.snapshot(authorization);
    }

    @PostMapping("/reservations")
    public AppReservationDto reserve(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody AppReserveRequest request) {
        return appMobileService.reserve(authorization, request);
    }

    @DeleteMapping("/reservations/{id}")
    public AppReservationDto cancel(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable String id) {
        return appMobileService.cancel(authorization, id);
    }

    @PostMapping("/reservations/{id}/arrive")
    public AppReservationDto arrive(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable String id) {
        return appMobileService.arrive(authorization, id);
    }
}
