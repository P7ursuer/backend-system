package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.entity.Beacon;
import com.backend.backend_system.service.BeaconService;
import lombok.Data;
import com.backend.backend_system.common.annotation.OperLog;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@OperLog(title = "信标管理")
@RestController
@RequestMapping("/api/beacon")
@RequiredArgsConstructor
public class BeaconController {

    private final BeaconService beaconService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('beacon:list')")
    public Result<PageResult<Beacon>> list(@RequestParam(required = false) Long lotId,
                                           @RequestParam(required = false) Long areaId,
                                           @RequestParam(required = false) String status,
                                           @RequestParam(required = false) String keyword,
                                           PageQuery pageQuery) {
        return Result.ok(beaconService.page(lotId, areaId, status, keyword, pageQuery));
    }

    @GetMapping("/area/{areaId}")
    @PreAuthorize("hasAuthority('beacon:list')")
    public Result<List<Beacon>> listByArea(@PathVariable Long areaId) {
        return Result.ok(beaconService.listByArea(areaId));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('beacon:edit')")
    public Result<Void> create(@RequestBody Beacon beacon) {
        beaconService.create(beacon);
        return Result.ok();
    }

    @PutMapping
    @PreAuthorize("hasAuthority('beacon:edit')")
    public Result<Void> update(@RequestBody Beacon beacon) {
        beaconService.update(beacon);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('beacon:edit')")
    public Result<Void> delete(@PathVariable Long id) {
        beaconService.delete(id);
        return Result.ok();
    }

    @PostMapping("/import")
    @PreAuthorize("hasAuthority('beacon:import')")
    public Result<Map<String, Object>> importCsv(@RequestBody BeaconImportRequest request) {
        return Result.ok(beaconService.importCsv(request.getAreaId(), request.getCsv()));
    }

    @Data
    public static class BeaconImportRequest {
        private Long areaId;
        private String csv;
    }
}
