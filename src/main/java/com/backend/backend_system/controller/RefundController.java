package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.dto.RefundRequest;
import com.backend.backend_system.entity.RefundRecord;
import com.backend.backend_system.service.RefundService;
import com.backend.backend_system.common.annotation.OperLog;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@OperLog(title = "退款管理")
@RestController
@RequestMapping("/api/refund")
@RequiredArgsConstructor
public class RefundController {

    private final RefundService refundService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('refund:list')")
    public Result<PageResult<RefundRecord>> list(@RequestParam(required = false) String orderNo,
                                                 @RequestParam(required = false) String status,
                                                 PageQuery pageQuery) {
        return Result.ok(refundService.page(orderNo, status, pageQuery));
    }

    @PostMapping("/apply")
    @PreAuthorize("hasAuthority('refund:apply')")
    public Result<Void> apply(@RequestBody RefundRequest request) {
        refundService.apply(request);
        return Result.ok();
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('refund:approve')")
    public Result<Void> approve(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        boolean approved = Boolean.parseBoolean(String.valueOf(body.getOrDefault("approved", false)));
        String remark = body.get("remark") == null ? null : String.valueOf(body.get("remark"));
        refundService.approve(id, approved, remark);
        return Result.ok();
    }
}
