package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.entity.SysConfig;
import com.backend.backend_system.service.SysConfigService;
import com.backend.backend_system.common.annotation.OperLog;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@OperLog(title = "参数配置")
@RestController
@RequestMapping("/api/system/config")
@RequiredArgsConstructor
public class SysConfigController {

    private final SysConfigService configService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:config:list')")
    public Result<PageResult<SysConfig>> list(@RequestParam(required = false) String configName, PageQuery pageQuery) {
        return Result.ok(configService.page(configName, pageQuery));
    }

    @GetMapping("/key/{key}")
    public Result<String> getValue(@PathVariable String key) {
        return Result.ok(configService.getValue(key));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('system:config:add')")
    public Result<Void> create(@RequestBody SysConfig config) {
        configService.create(config);
        return Result.ok();
    }

    @PutMapping
    @PreAuthorize("hasAuthority('system:config:edit')")
    public Result<Void> update(@RequestBody SysConfig config) {
        configService.update(config);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:config:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        configService.delete(id);
        return Result.ok();
    }
}
