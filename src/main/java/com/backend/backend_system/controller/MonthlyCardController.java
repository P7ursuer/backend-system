package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.entity.MonthlyCard;
import com.backend.backend_system.service.MonthlyCardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/monthly-card")
@RequiredArgsConstructor
public class MonthlyCardController {

    private final MonthlyCardService monthlyCardService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('monthlyCard:list')")
    public Result<PageResult<MonthlyCard>> list(@RequestParam(required = false) String plateNo,
                                                @RequestParam(required = false) String status,
                                                PageQuery pageQuery) {
        return Result.ok(monthlyCardService.page(plateNo, status, pageQuery));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('monthlyCard:list')")
    public Result<MonthlyCard> get(@PathVariable Long id) {
        return Result.ok(monthlyCardService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('monthlyCard:add')")
    public Result<Void> create(@RequestBody MonthlyCard card) {
        monthlyCardService.create(card);
        return Result.ok();
    }

    @PutMapping
    @PreAuthorize("hasAuthority('monthlyCard:edit')")
    public Result<Void> update(@RequestBody MonthlyCard card) {
        monthlyCardService.update(card);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('monthlyCard:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        monthlyCardService.delete(id);
        return Result.ok();
    }
}
