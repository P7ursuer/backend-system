package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.dto.indoor.LotAppProfileDto;
import com.backend.backend_system.entity.ParkingLot;
import com.backend.backend_system.service.ParkingLotService;
import com.backend.backend_system.common.annotation.OperLog;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@OperLog(title = "停车场管理")
@RestController
@RequestMapping("/api/lot")
@RequiredArgsConstructor
public class ParkingLotController {

    private final ParkingLotService lotService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('lot:list')")
    public Result<PageResult<ParkingLot>> list(@RequestParam(required = false) String lotName,
                                               @RequestParam(required = false) Integer status,
                                               PageQuery pageQuery) {
        return Result.ok(lotService.page(lotName, status, pageQuery));
    }

    @GetMapping("/all")
    public Result<List<ParkingLot>> all() {
        return Result.ok(lotService.listAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('lot:list')")
    public Result<ParkingLot> get(@PathVariable Long id) {
        return Result.ok(lotService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('lot:add')")
    public Result<Void> create(@RequestBody ParkingLot lot) {
        lotService.create(lot);
        return Result.ok();
    }

    @PutMapping
    @PreAuthorize("hasAuthority('lot:edit')")
    public Result<Void> update(@RequestBody ParkingLot lot) {
        lotService.update(lot);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('lot:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        lotService.delete(id);
        return Result.ok();
    }

    // ---------------------------------------------------------------- App 展示配置

    @GetMapping("/{id}/app-profile")
    @PreAuthorize("hasAuthority('lot:list')")
    public Result<LotAppProfileDto> getAppProfile(@PathVariable Long id) {
        return Result.ok(lotService.getAppProfile(id));
    }

    @PutMapping("/{id}/app-profile")
    @PreAuthorize("hasAuthority('lot:edit')")
    public Result<LotAppProfileDto> saveAppProfile(@PathVariable Long id,
                                                   @RequestBody LotAppProfileDto dto) {
        return Result.ok(lotService.saveAppProfile(id, dto));
    }
}
