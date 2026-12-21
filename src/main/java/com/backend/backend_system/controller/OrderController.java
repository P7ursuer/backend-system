package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.dto.OrderCreateRequest;
import com.backend.backend_system.entity.ParkingOrder;
import com.backend.backend_system.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('order:list')")
    public Result<PageResult<ParkingOrder>> list(@RequestParam(required = false) String plateNo,
                                                 @RequestParam(required = false) String payStatus,
                                                 @RequestParam(required = false) Long lotId,
                                                 PageQuery pageQuery) {
        return Result.ok(orderService.page(plateNo, payStatus, lotId, pageQuery));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('order:detail')")
    public Result<ParkingOrder> detail(@PathVariable Long id) {
        return Result.ok(orderService.detail(id));
    }

    @GetMapping("/no/{orderNo}")
    @PreAuthorize("hasAuthority('order:detail')")
    public Result<ParkingOrder> byNo(@PathVariable String orderNo) {
        return Result.ok(orderService.getByOrderNo(orderNo));
    }

    @PostMapping("/create")
    @PreAuthorize("hasAuthority('order:create')")
    public Result<ParkingOrder> create(@RequestBody OrderCreateRequest request) {
        return Result.ok(orderService.create(request));
    }

    @PostMapping("/supplement")
    @PreAuthorize("hasAuthority('order:supplement')")
    public Result<ParkingOrder> supplement(@RequestBody OrderCreateRequest request) {
        return Result.ok(orderService.supplement(request));
    }
}
