package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.dto.SpaceBatchRequest;
import com.backend.backend_system.entity.ParkingSpace;
import com.backend.backend_system.service.ParkingSpaceService;
import com.backend.backend_system.common.annotation.OperLog;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@OperLog(title = "车位管理")
@RestController
@RequestMapping("/api/space")
@RequiredArgsConstructor
public class ParkingSpaceController {

    private final ParkingSpaceService spaceService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('space:list')")
    public Result<PageResult<ParkingSpace>> list(@RequestParam(required = false) Long lotId,
                                                 @RequestParam(required = false) Long areaId,
                                                 @RequestParam(required = false) String spaceNo,
                                                 @RequestParam(required = false) String status,
                                                 PageQuery pageQuery) {
        return Result.ok(spaceService.page(lotId, areaId, spaceNo, status, pageQuery));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('space:list')")
    public Result<ParkingSpace> get(@PathVariable Long id) {
        return Result.ok(spaceService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('space:add')")
    public Result<Void> create(@RequestBody ParkingSpace space) {
        spaceService.create(space);
        return Result.ok();
    }

    @PostMapping("/batch")
    @PreAuthorize("hasAuthority('space:add')")
    public Result<Integer> batchCreate(@RequestBody SpaceBatchRequest request) {
        return Result.ok(spaceService.batchCreate(request));
    }

    @PutMapping
    @PreAuthorize("hasAuthority('space:edit')")
    public Result<Void> update(@RequestBody ParkingSpace space) {
        spaceService.update(space);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('space:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        spaceService.delete(id);
        return Result.ok();
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('space:status')")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam String status) {
        spaceService.updateStatus(id, status);
        return Result.ok();
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('space:stats')")
    public Result<Map<String, Object>> stats(@RequestParam Long lotId) {
        return Result.ok(spaceService.stats(lotId));
    }
}
