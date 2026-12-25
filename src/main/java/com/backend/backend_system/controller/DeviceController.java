package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.entity.Device;
import com.backend.backend_system.entity.DeviceAlarm;
import com.backend.backend_system.entity.OpenGateRecord;
import com.backend.backend_system.service.DeviceService;
import com.backend.backend_system.common.annotation.OperLog;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@OperLog(title = "设备管理")
@RestController
@RequestMapping("/api/device")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('device:list')")
    public Result<PageResult<Device>> list(@RequestParam(required = false) Long lotId,
                                           @RequestParam(required = false) String deviceType,
                                           @RequestParam(required = false) String deviceName,
                                           @RequestParam(required = false) String status,
                                           PageQuery pageQuery) {
        return Result.ok(deviceService.page(lotId, deviceType, deviceName, status, pageQuery));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('device:list')")
    public Result<Device> get(@PathVariable Long id) {
        return Result.ok(deviceService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('device:add')")
    public Result<Void> create(@RequestBody Device device) {
        deviceService.create(device);
        return Result.ok();
    }

    @PutMapping
    @PreAuthorize("hasAuthority('device:edit')")
    public Result<Void> update(@RequestBody Device device) {
        deviceService.update(device);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('device:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        deviceService.delete(id);
        return Result.ok();
    }

    @PostMapping("/{id}/heartbeat")
    @PreAuthorize("hasAuthority('device:heartbeat')")
    public Result<Void> heartbeat(@PathVariable Long id, @RequestParam String status) {
        deviceService.heartbeat(id, status);
        return Result.ok();
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('device:edit')")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam String status) {
        deviceService.updateStatus(id, status);
        return Result.ok();
    }

    @PostMapping("/{id}/openGate")
    @PreAuthorize("hasAuthority('device:openGate')")
    public Result<Void> openGate(@PathVariable Long id,
                                 @RequestParam(required = false) String plateNo,
                                 @RequestParam(required = false) String reason,
                                 @RequestParam(required = false) String imageUrl) {
        deviceService.openGate(id, plateNo, reason, imageUrl);
        return Result.ok();
    }

    // ---- 告警 ----
    @GetMapping("/alarm/list")
    @PreAuthorize("hasAuthority('device:alarm')")
    public Result<PageResult<DeviceAlarm>> alarmList(@RequestParam(required = false) Long deviceId,
                                                     @RequestParam(required = false) String status,
                                                     PageQuery pageQuery) {
        return Result.ok(deviceService.alarmPage(deviceId, status, pageQuery));
    }

    @PostMapping("/alarm")
    @PreAuthorize("hasAuthority('device:alarm')")
    public Result<Void> alarmCreate(@RequestBody DeviceAlarm alarm) {
        deviceService.alarmCreate(alarm);
        return Result.ok();
    }

    @PutMapping("/alarm/{id}/process")
    @PreAuthorize("hasAuthority('device:alarm')")
    public Result<Void> alarmProcess(@PathVariable Long id, @RequestBody Map<String, String> body) {
        deviceService.alarmProcess(id, body.get("processResult"));
        return Result.ok();
    }
}
