package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.dto.RefundRequest;
import com.backend.backend_system.entity.ParkingOrder;
import com.backend.backend_system.entity.RefundRecord;
import com.backend.backend_system.mapper.ParkingOrderMapper;
import com.backend.backend_system.mapper.RefundRecordMapper;
import com.backend.backend_system.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefundService {

    private final RefundRecordMapper refundRecordMapper;
    private final ParkingOrderMapper orderMapper;
    private final DataScopeService dataScopeService;

    public PageResult<RefundRecord> page(String orderNo, String status, PageQuery pageQuery) {
        java.util.List<Long> lotIds = dataScopeService.lotIds();
        return PageResult.of(refundRecordMapper.count(orderNo, status, lotIds),
                refundRecordMapper.selectPage(orderNo, status, lotIds,
                        pageQuery.getOffset(), pageQuery.getLimit()));
    }

    /**
     * 申请退款（进入待审批）
     */
    public void apply(RefundRequest request) {
        ParkingOrder order = orderMapper.findByOrderNo(request.getOrderNo());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!"PAID".equals(order.getPayStatus())) {
            throw new BusinessException("仅已支付订单可申请退款");
        }
        RefundRecord record = new RefundRecord();
        record.setOrderNo(request.getOrderNo());
        record.setRefundNo("RF" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
        record.setAmount(request.getAmount() == null ? order.getPayAmount() : request.getAmount());
        record.setReason(request.getReason());
        record.setStatus("PENDING");
        record.setApplyBy(SecurityUtils.getUsername());
        refundRecordMapper.insert(record);
    }

    /**
     * 退款审批：通过则回写订单状态为已退款
     */
    @Transactional
    public void approve(Long id, boolean approved, String remark) {
        RefundRecord record = refundRecordMapper.findById(id);
        if (record == null) {
            throw new BusinessException("退款单不存在");
        }
        String status = approved ? "REFUNDED" : "REJECTED";
        refundRecordMapper.approve(id, status, SecurityUtils.getUsername(), remark);
        if (approved) {
            orderMapper.markRefunded(record.getOrderNo());
        }
    }
}
