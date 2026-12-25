package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.entity.VehicleList;
import com.backend.backend_system.service.VehicleListService;
import com.backend.backend_system.common.annotation.OperLog;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@OperLog(title = "黑白名单")
@RestController
@RequestMapping("/api/vehicle-list")
@RequiredArgsConstructor
public class VehicleListController {

    private final VehicleListService vehicleListService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('vehicleList:list')")
    public Result<PageResult<VehicleList>> list(@RequestParam(required = false) String plateNo,
                                                @RequestParam(required = false) String listType,
                                                PageQuery pageQuery) {
        return Result.ok(vehicleListService.page(plateNo, listType, pageQuery));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('vehicleList:add')")
    public Result<Void> create(@RequestBody VehicleList list) {
        vehicleListService.create(list);
        return Result.ok();
    }

    @PutMapping
    @PreAuthorize("hasAuthority('vehicleList:edit')")
    public Result<Void> update(@RequestBody VehicleList list) {
        vehicleListService.update(list);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('vehicleList:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        vehicleListService.delete(id);
        return Result.ok();
    }
}
