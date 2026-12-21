package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.dto.PaymentCallbackRequest;
import com.backend.backend_system.entity.PaymentRecord;
import com.backend.backend_system.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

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
}
