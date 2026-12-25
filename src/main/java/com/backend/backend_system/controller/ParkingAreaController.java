package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.entity.ParkingArea;
import com.backend.backend_system.service.ParkingAreaService;
import com.backend.backend_system.common.annotation.OperLog;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@OperLog(title = "区域管理")
@RestController
@RequestMapping("/api/area")
@RequiredArgsConstructor
public class ParkingAreaController {

    private final ParkingAreaService areaService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('area:list')")
    public Result<PageResult<ParkingArea>> list(@RequestParam(required = false) Long lotId,
                                                @RequestParam(required = false) String areaName,
                                                PageQuery pageQuery) {
        return Result.ok(areaService.page(lotId, areaName, pageQuery));
    }

    @GetMapping("/lot/{lotId}")
    public Result<List<ParkingArea>> listByLot(@PathVariable Long lotId) {
        return Result.ok(areaService.listByLot(lotId));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('area:add')")
    public Result<Void> create(@RequestBody ParkingArea area) {
        areaService.create(area);
        return Result.ok();
    }

    @PutMapping
    @PreAuthorize("hasAuthority('area:edit')")
    public Result<Void> update(@RequestBody ParkingArea area) {
        areaService.update(area);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('area:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        areaService.delete(id);
        return Result.ok();
    }
}
