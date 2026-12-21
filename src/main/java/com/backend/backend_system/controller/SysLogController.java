package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.entity.SysOperLog;
import com.backend.backend_system.service.SysLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/system/log")
@RequiredArgsConstructor
public class SysLogController {

    private final SysLogService logService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:log:list')")
    public Result<PageResult<SysOperLog>> list(@RequestParam(required = false) String operName,
                                               @RequestParam(required = false) String title,
                                               PageQuery pageQuery) {
        return Result.ok(logService.page(operName, title, pageQuery));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:log:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        logService.delete(id);
        return Result.ok();
    }
}
