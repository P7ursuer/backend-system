package com.backend.backend_system.controller;

import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.dto.indoor.IndoorGraphDto;
import com.backend.backend_system.dto.indoor.IndoorGraphImportRequest;
import com.backend.backend_system.dto.indoor.IndoorPlanRequest;
import com.backend.backend_system.entity.ParkingArea;
import com.backend.backend_system.service.IndoorAssetService;
import com.backend.backend_system.common.annotation.OperLog;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 管理端室内导航资产配置
 */
@OperLog(title = "导航配置")
@RestController
@RequestMapping("/api/indoor")
@RequiredArgsConstructor
public class IndoorController {

    private final IndoorAssetService indoorAssetService;

    @GetMapping("/areas/{areaId}/plan")
    @PreAuthorize("hasAuthority('indoor:map:edit')")
    public Result<ParkingArea> getPlan(@PathVariable Long areaId) {
        return Result.ok(indoorAssetService.getPlan(areaId));
    }

    @PutMapping("/areas/{areaId}/plan")
    @PreAuthorize("hasAuthority('indoor:map:edit')")
    public Result<ParkingArea> savePlan(@PathVariable Long areaId,
                                        @RequestBody IndoorPlanRequest request) {
        return Result.ok(indoorAssetService.savePlan(areaId, request));
    }

    @GetMapping("/areas/{areaId}/graph")
    @PreAuthorize("hasAuthority('indoor:graph:edit')")
    public Result<IndoorGraphDto> getGraph(@PathVariable Long areaId) {
        return Result.ok(indoorAssetService.getGraph(areaId));
    }

    @PutMapping("/areas/{areaId}/graph")
    @PreAuthorize("hasAuthority('indoor:graph:edit')")
    public Result<IndoorGraphDto> saveGraph(@PathVariable Long areaId,
                                            @RequestBody IndoorGraphDto dto) {
        return Result.ok(indoorAssetService.saveGraph(areaId, dto));
    }

    /** 预检：返回连通性、覆盖率、越界等问题清单 */
    @GetMapping("/areas/{areaId}/validate")
    @PreAuthorize("hasAuthority('indoor:graph:edit')")
    public Result<List<Map<String, Object>>> validate(@PathVariable Long areaId) {
        return Result.ok(indoorAssetService.validate(areaId));
    }

    @OperLog(title = "室内导航", businessType = "发布导航")
    @PostMapping("/areas/{areaId}/publish")
    @PreAuthorize("hasAuthority('indoor:graph:publish')")
    public Result<List<Map<String, Object>>> publish(@PathVariable Long areaId) {
        return Result.ok(indoorAssetService.publish(areaId));
    }

    @PostMapping("/areas/{areaId}/graph/import")
    @PreAuthorize("hasAuthority('indoor:graph:edit')")
    public Result<Map<String, Object>> importGraph(@PathVariable Long areaId,
                                                   @RequestBody IndoorGraphImportRequest request) {
        return Result.ok(indoorAssetService.importGraph(areaId, request.getGraph(), request.getCsv()));
    }

    @PostMapping("/areas/{areaId}/graph/auto")
    @PreAuthorize("hasAuthority('indoor:graph:edit')")
    public Result<IndoorGraphDto> autoGenerate(@PathVariable Long areaId) {
        return Result.ok(indoorAssetService.autoGenerate(areaId));
    }
}
