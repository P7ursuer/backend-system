package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * App 发票申请：一笔订单只允许申请一次，后台开票或驳回。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class InvoiceRequest extends BaseEntity {

    private Long userId;
    private String orderNo;
    private String plateNo;
    private BigDecimal amount;
    private String titleType;
    private String titleName;
    private String taxNo;
    private String email;
    private String status;
    private String remark;
}
