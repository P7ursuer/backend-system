package com.backend.backend_system.controller;

import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.service.SyncRevService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/sync")
@RequiredArgsConstructor
public class SyncController {

    private final SyncRevService syncRevService;

    /** 当前全局配置版本，便于联调与排障 */
    @GetMapping("/rev")
    public Result<Map<String, Object>> rev() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("rev", syncRevService.currentRev());
        return Result.ok(data);
    }
}
