package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.entity.ExceptionRecord;
import com.backend.backend_system.service.DeviceService;
import com.backend.backend_system.service.ExceptionService;
import com.backend.backend_system.common.annotation.OperLog;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@OperLog(title = "异常处理")
@RestController
@RequestMapping("/api/exception")
@RequiredArgsConstructor
public class ExceptionController {

    private final ExceptionService exceptionService;
    private final DeviceService deviceService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('exception:list')")
    public Result<PageResult<ExceptionRecord>> list(@RequestParam(required = false) String plateNo,
                                                    @RequestParam(required = false) String exceptionType,
                                                    @RequestParam(required = false) String handleStatus,
                                                    PageQuery pageQuery) {
        return Result.ok(exceptionService.page(plateNo, exceptionType, handleStatus, pageQuery));
    }

    @PostMapping("/report")
    @PreAuthorize("hasAuthority('exception:list')")
    public Result<Void> report(@RequestBody ExceptionRecord record) {
        exceptionService.report(record);
        return Result.ok();
    }

    @PutMapping("/{id}/handle")
    @PreAuthorize("hasAuthority('exception:handle')")
    public Result<Void> handle(@PathVariable Long id, @RequestBody Map<String, String> body) {
        exceptionService.handle(id, body.get("handleType"), body.get("orderNo"));
        return Result.ok();
    }

    @PostMapping("/openGate")
    @PreAuthorize("hasAuthority('gate:open')")
    public Result<Void> openGate(@RequestParam Long deviceId,
                                 @RequestParam(required = false) String plateNo,
                                 @RequestParam(required = false) String reason,
                                 @RequestParam(required = false) String imageUrl) {
        deviceService.openGate(deviceId, plateNo, reason, imageUrl);
        return Result.ok();
    }

    @GetMapping("/openGate/records")
    @PreAuthorize("hasAuthority('gate:open')")
    public Result<PageResult<?>> gateRecords(@RequestParam(required = false) String plateNo, PageQuery pageQuery) {
        return Result.ok(deviceService.gateRecords(plateNo, pageQuery));
    }
}
