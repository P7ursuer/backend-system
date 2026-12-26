package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.annotation.OperLog;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.entity.InvoiceRequest;
import com.backend.backend_system.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 发票管理：处理 App 提交的开票申请。
 */
@OperLog(title = "发票管理")
@RestController
@RequestMapping("/api/invoice")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('invoice:list')")
    public Result<PageResult<InvoiceRequest>> list(@RequestParam(required = false) String plateNo,
                                                   @RequestParam(required = false) String status,
                                                   PageQuery pageQuery) {
        return Result.ok(invoiceService.page(plateNo, status, pageQuery));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('invoice:list')")
    public Result<InvoiceRequest> detail(@PathVariable Long id) {
        return Result.ok(invoiceService.detail(id));
    }

    /** 开票：remark 记录发票号或下载地址 */
    @OperLog(title = "发票管理", businessType = "开票")
    @PutMapping("/{id}/issue")
    @PreAuthorize("hasAuthority('invoice:issue')")
    public Result<InvoiceRequest> issue(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> body) {
        String remark = body == null || body.get("remark") == null ? null : String.valueOf(body.get("remark"));
        return Result.ok(invoiceService.issue(id, remark));
    }

    /** 驳回：remark 必填，作为驳回原因回显给车主 */
    @OperLog(title = "发票管理", businessType = "驳回开票")
    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAuthority('invoice:issue')")
    public Result<InvoiceRequest> reject(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> body) {
        String remark = body == null || body.get("remark") == null ? null : String.valueOf(body.get("remark"));
        return Result.ok(invoiceService.reject(id, remark));
    }
}
