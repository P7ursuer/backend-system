package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.entity.FeeRule;
import com.backend.backend_system.entity.FeeRuleTemplate;
import com.backend.backend_system.service.FeeRuleService;
import com.backend.backend_system.common.annotation.OperLog;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@OperLog(title = "计费规则")
@RestController
@RequestMapping("/api/fee-rule")
@RequiredArgsConstructor
public class FeeRuleController {

    private final FeeRuleService feeRuleService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('feeRule:list')")
    public Result<PageResult<FeeRule>> list(@RequestParam(required = false) Long lotId,
                                            @RequestParam(required = false) String vehicleCategory,
                                            PageQuery pageQuery) {
        return Result.ok(feeRuleService.page(lotId, vehicleCategory, pageQuery));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('feeRule:list')")
    public Result<FeeRule> get(@PathVariable Long id) {
        return Result.ok(feeRuleService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('feeRule:add')")
    public Result<Void> create(@RequestBody FeeRule rule) {
        feeRuleService.create(rule);
        return Result.ok();
    }

    @PutMapping
    @PreAuthorize("hasAuthority('feeRule:edit')")
    public Result<Void> update(@RequestBody FeeRule rule) {
        feeRuleService.update(rule);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('feeRule:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        feeRuleService.delete(id);
        return Result.ok();
    }

    // ---- 收费模板 ----
    @GetMapping("/template/list")
    @PreAuthorize("hasAuthority('feeRule:list')")
    public Result<PageResult<FeeRuleTemplate>> templateList(@RequestParam(required = false) String templateName,
                                                            PageQuery pageQuery) {
        return Result.ok(feeRuleService.templatePage(templateName, pageQuery));
    }

    @PostMapping("/template")
    @PreAuthorize("hasAuthority('feeRule:add')")
    public Result<Void> createTemplate(@RequestBody FeeRuleTemplate template) {
        feeRuleService.createTemplate(template);
        return Result.ok();
    }

    @PutMapping("/template")
    @PreAuthorize("hasAuthority('feeRule:edit')")
    public Result<Void> updateTemplate(@RequestBody FeeRuleTemplate template) {
        feeRuleService.updateTemplate(template);
        return Result.ok();
    }

    @DeleteMapping("/template/{id}")
    @PreAuthorize("hasAuthority('feeRule:delete')")
    public Result<Void> deleteTemplate(@PathVariable Long id) {
        feeRuleService.deleteTemplate(id);
        return Result.ok();
    }
}
