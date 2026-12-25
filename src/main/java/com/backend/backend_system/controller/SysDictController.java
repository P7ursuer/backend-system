package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.entity.SysDictData;
import com.backend.backend_system.entity.SysDictType;
import com.backend.backend_system.service.SysDictService;
import com.backend.backend_system.common.annotation.OperLog;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@OperLog(title = "字典管理")
@RestController
@RequestMapping("/api/system/dict")
@RequiredArgsConstructor
public class SysDictController {

    private final SysDictService dictService;

    // ---- 字典类型 ----
    @GetMapping("/type/list")
    @PreAuthorize("hasAuthority('system:dict:list')")
    public Result<PageResult<SysDictType>> typeList(@RequestParam(required = false) String dictName,
                                                    @RequestParam(required = false) String dictType,
                                                    PageQuery pageQuery) {
        return Result.ok(dictService.pageType(dictName, dictType, pageQuery));
    }

    @PostMapping("/type")
    @PreAuthorize("hasAuthority('system:dict:add')")
    public Result<Void> createType(@RequestBody SysDictType type) {
        dictService.createType(type);
        return Result.ok();
    }

    @PutMapping("/type")
    @PreAuthorize("hasAuthority('system:dict:edit')")
    public Result<Void> updateType(@RequestBody SysDictType type) {
        dictService.updateType(type);
        return Result.ok();
    }

    @DeleteMapping("/type/{id}")
    @PreAuthorize("hasAuthority('system:dict:delete')")
    public Result<Void> deleteType(@PathVariable Long id) {
        dictService.deleteType(id);
        return Result.ok();
    }

    // ---- 字典数据 ----
    @GetMapping("/data/list")
    @PreAuthorize("hasAuthority('system:dict:list')")
    public Result<PageResult<SysDictData>> dataList(@RequestParam(required = false) String dictType,
                                                    @RequestParam(required = false) String dictLabel,
                                                    PageQuery pageQuery) {
        return Result.ok(dictService.pageData(dictType, dictLabel, pageQuery));
    }

    @GetMapping("/data/type/{dictType}")
    public Result<List<SysDictData>> dataByType(@PathVariable String dictType) {
        return Result.ok(dictService.listByType(dictType));
    }

    @PostMapping("/data")
    @PreAuthorize("hasAuthority('system:dict:add')")
    public Result<Void> createData(@RequestBody SysDictData data) {
        dictService.createData(data);
        return Result.ok();
    }

    @PutMapping("/data")
    @PreAuthorize("hasAuthority('system:dict:edit')")
    public Result<Void> updateData(@RequestBody SysDictData data) {
        dictService.updateData(data);
        return Result.ok();
    }

    @DeleteMapping("/data/{id}")
    @PreAuthorize("hasAuthority('system:dict:delete')")
    public Result<Void> deleteData(@PathVariable Long id) {
        dictService.deleteData(id);
        return Result.ok();
    }
}
