package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.entity.Vehicle;
import com.backend.backend_system.service.VehicleService;
import com.backend.backend_system.common.annotation.OperLog;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@OperLog(title = "车辆档案")
@RestController
@RequestMapping("/api/vehicle")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('vehicle:list')")
    public Result<PageResult<Vehicle>> list(@RequestParam(required = false) String plateNo,
                                            @RequestParam(required = false) String vehicleCategory,
                                            PageQuery pageQuery) {
        return Result.ok(vehicleService.page(plateNo, vehicleCategory, pageQuery));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('vehicle:list')")
    public Result<Vehicle> get(@PathVariable Long id) {
        return Result.ok(vehicleService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('vehicle:add')")
    public Result<Void> create(@RequestBody Vehicle vehicle) {
        vehicleService.create(vehicle);
        return Result.ok();
    }

    @PutMapping
    @PreAuthorize("hasAuthority('vehicle:edit')")
    public Result<Void> update(@RequestBody Vehicle vehicle) {
        vehicleService.update(vehicle);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('vehicle:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        vehicleService.delete(id);
        return Result.ok();
    }
}
