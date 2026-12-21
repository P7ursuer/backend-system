package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.entity.VehicleAccessRecord;
import com.backend.backend_system.service.AccessRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/access-record")
@RequiredArgsConstructor
public class AccessRecordController {

    private final AccessRecordService accessRecordService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('accessRecord:list')")
    public Result<PageResult<VehicleAccessRecord>> list(@RequestParam(required = false) String plateNo,
                                                        @RequestParam(required = false) String entranceExit,
                                                        @RequestParam(required = false) Long lotId,
                                                        PageQuery pageQuery) {
        return Result.ok(accessRecordService.page(plateNo, entranceExit, lotId, pageQuery));
    }

    @PutMapping("/{id}/correct")
    @PreAuthorize("hasAuthority('accessRecord:correct')")
    public Result<Void> correct(@PathVariable Long id, @RequestParam String plateNo) {
        accessRecordService.correct(id, plateNo);
        return Result.ok();
    }
}
