package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.dto.OrderCreateRequest;
import com.backend.backend_system.entity.ParkingOrder;
import com.backend.backend_system.service.AccessRecordService;
import com.backend.backend_system.service.OrderService;
import com.backend.backend_system.common.annotation.OperLog;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@OperLog(title = "停车订单")
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final AccessRecordService accessRecordService;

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

    /** 确认出场：补一条出场记录并按入场时长结算，适合没有道闸时人工放行 */
    @PostMapping("/{id}/exit")
    @PreAuthorize("hasAuthority('order:supplement')")
    public Result<ParkingOrder> exit(@PathVariable Long id) {
        return Result.ok(accessRecordService.checkOut(id));
    }

    /** 订单减免：后台对未支付订单设置优惠金额，实付 = 应付 - 减免 */
    @PostMapping("/{id}/discount")
    @PreAuthorize("hasAuthority('order:supplement')")
    public Result<ParkingOrder> discount(@PathVariable Long id,
                                         @RequestBody java.util.Map<String, Object> body) {
        java.math.BigDecimal amount = body == null || body.get("amount") == null
                ? java.math.BigDecimal.ZERO
                : new java.math.BigDecimal(String.valueOf(body.get("amount")));
        String reason = body == null || body.get("reason") == null ? null : String.valueOf(body.get("reason"));
        return Result.ok(orderService.applyDiscount(id, amount, reason));
    }
}
