package com.backend.backend_system.controller;

import com.backend.backend_system.dto.ExportQuery;
import com.backend.backend_system.service.ExportService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

/**
 * 全站数据导出：按业务类型输出 CSV，权限统一为 export:data。
 */
@RestController
@RequestMapping("/api/export")
@RequiredArgsConstructor
public class ExportController {

    private final ExportService exportService;

    @GetMapping("/{type}")
    @PreAuthorize("hasAuthority('export:data')")
    public void export(@PathVariable String type, ExportQuery query, HttpServletResponse response)
            throws IOException {
        exportService.export(type, query, response);
    }
}
