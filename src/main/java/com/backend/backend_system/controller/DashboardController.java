package com.backend.backend_system.controller;

import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/overview")
    @PreAuthorize("hasAuthority('dashboard:overview')")
    public Result<Map<String, Object>> overview() {
        return Result.ok(dashboardService.overview());
    }

    @GetMapping("/income")
    @PreAuthorize("hasAuthority('dashboard:income')")
    public Result<Map<String, Object>> income(@RequestParam(defaultValue = "7") int days) {
        return Result.ok(dashboardService.income(days));
    }

    /**
     * 大屏：单个停车场的实时车位快照（前端轮询刷新，手动切换车场）
     */
    @GetMapping("/screen")
    @PreAuthorize("hasAuthority('dashboard:screen')")
    public Result<Map<String, Object>> screen(@RequestParam Long lotId) {
        return Result.ok(dashboardService.screen(lotId));
    }
}
