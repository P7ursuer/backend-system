package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.dto.AdminReservationDto;
import com.backend.backend_system.service.AdminReservationService;
import com.backend.backend_system.common.annotation.OperLog;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@OperLog(title = "车位预约")
@RestController
@RequestMapping("/api/reservation")
@RequiredArgsConstructor
public class AdminReservationController {

    private final AdminReservationService adminReservationService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('reservation:list')")
    public Result<PageResult<AdminReservationDto>> list(@RequestParam(required = false) String status,
                                                        @RequestParam(required = false) Long lotId,
                                                        @RequestParam(required = false) String phone,
                                                        PageQuery pageQuery) {
        return Result.ok(adminReservationService.page(status, lotId, phone, pageQuery));
    }

    @OperLog(title = "车位预约", businessType = "强制取消")
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('reservation:forceCancel')")
    public Result<Void> forceCancel(@PathVariable String id) {
        adminReservationService.forceCancel(id);
        return Result.ok();
    }
}
