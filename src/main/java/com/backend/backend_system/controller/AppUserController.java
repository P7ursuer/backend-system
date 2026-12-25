package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.entity.AppUser;
import com.backend.backend_system.service.AppUserService;
import com.backend.backend_system.common.annotation.OperLog;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@OperLog(title = "车主账号")
@RestController
@RequestMapping("/api/app-user")
@RequiredArgsConstructor
public class AppUserController {

    private final AppUserService appUserService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('appUser:list')")
    public Result<PageResult<AppUser>> list(@RequestParam(required = false) String username,
                                            @RequestParam(required = false) String phone,
                                            @RequestParam(required = false) Integer status,
                                            PageQuery pageQuery) {
        return Result.ok(appUserService.page(username, phone, status, pageQuery));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('appUser:disable')")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        appUserService.updateStatus(id, status);
        return Result.ok();
    }
}
