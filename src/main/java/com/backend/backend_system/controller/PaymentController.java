package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.dto.PaymentCallbackRequest;
import com.backend.backend_system.entity.ParkingOrder;
import com.backend.backend_system.entity.PaymentRecord;
import com.backend.backend_system.service.PaymentService;
import com.backend.backend_system.common.annotation.OperLog;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@OperLog(title = "支付流水")
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('payment:list')")
    public Result<PageResult<PaymentRecord>> list(@RequestParam(required = false) String orderNo,
                                                  @RequestParam(required = false) String channel,
                                                  PageQuery pageQuery) {
        return Result.ok(paymentService.page(orderNo, channel, pageQuery));
    }

    @PostMapping("/callback")
    @PreAuthorize("hasAuthority('payment:callback')")
    public Result<Void> callback(@RequestBody PaymentCallbackRequest request) {
        paymentService.callback(request);
        return Result.ok();
    }

    /** 后台人工确认收款（现金/线下渠道），返回收款后的订单 */
    @OperLog(title = "停车订单", businessType = "确认收款")
    @PostMapping("/{orderNo}/confirm")
    @PreAuthorize("hasAuthority('payment:confirm')")
    public Result<ParkingOrder> confirm(@PathVariable String orderNo,
                                        @RequestParam(required = false, defaultValue = "CASH") String channel) {
        return Result.ok(paymentService.pay(orderNo, channel));
    }
}
