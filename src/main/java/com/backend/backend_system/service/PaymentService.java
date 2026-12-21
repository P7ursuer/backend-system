package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.dto.PaymentCallbackRequest;
import com.backend.backend_system.entity.ParkingOrder;
import com.backend.backend_system.entity.PaymentRecord;
import com.backend.backend_system.mapper.ParkingOrderMapper;
import com.backend.backend_system.mapper.PaymentRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRecordMapper paymentRecordMapper;
    private final ParkingOrderMapper orderMapper;

    public PageResult<PaymentRecord> page(String orderNo, String channel, PageQuery pageQuery) {
        return PageResult.of(paymentRecordMapper.count(orderNo, channel),
                paymentRecordMapper.selectPage(orderNo, channel, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    /**
     * 支付回调：记录流水并标记订单已支付
     */
    @Transactional
    public void callback(PaymentCallbackRequest request) {
        ParkingOrder order = orderMapper.findByOrderNo(request.getOrderNo());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if ("PAID".equals(order.getPayStatus())) {
            return;
        }
        PaymentRecord record = new PaymentRecord();
        record.setOrderNo(request.getOrderNo());
        record.setTransactionNo(request.getTransactionNo());
        record.setChannel(request.getChannel());
        record.setAmount(request.getAmount() == null ? order.getPayAmount() : request.getAmount());
        record.setStatus("SUCCESS");
        record.setNotifyTime(LocalDateTime.now());
        paymentRecordMapper.insert(record);

        orderMapper.markPaid(request.getOrderNo(), request.getChannel(), LocalDateTime.now(),
                record.getAmount());
    }
}
