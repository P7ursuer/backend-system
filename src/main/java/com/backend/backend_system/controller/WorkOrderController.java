package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.entity.WorkOrder;
import com.backend.backend_system.service.ExceptionService;
import com.backend.backend_system.common.annotation.OperLog;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@OperLog(title = "工单管理")
@RestController
@RequestMapping("/api/work-order")
@RequiredArgsConstructor
public class WorkOrderController {

    private final ExceptionService exceptionService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('workOrder:list')")
    public Result<PageResult<WorkOrder>> list(@RequestParam(required = false) String type,
                                              @RequestParam(required = false) String status,
                                              @RequestParam(required = false) String title,
                                              PageQuery pageQuery) {
        return Result.ok(exceptionService.workOrderPage(type, status, title, pageQuery));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('workOrder:list')")
    public Result<Void> create(@RequestBody WorkOrder order) {
        exceptionService.workOrderCreate(order);
        return Result.ok();
    }

    @PutMapping("/{id}/handle")
    @PreAuthorize("hasAuthority('workOrder:handle')")
    public Result<Void> handle(@PathVariable Long id, @RequestBody Map<String, String> body) {
        exceptionService.workOrderHandle(id, body.get("status"), body.get("assignee"));
        return Result.ok();
    }
}
