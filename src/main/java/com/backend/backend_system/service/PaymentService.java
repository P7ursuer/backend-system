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
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRecordMapper paymentRecordMapper;
    private final ParkingOrderMapper orderMapper;
    private final DataScopeService dataScopeService;

    public PageResult<PaymentRecord> page(String orderNo, String channel, PageQuery pageQuery) {
        java.util.List<Long> lotIds = dataScopeService.lotIds();
        return PageResult.of(paymentRecordMapper.count(orderNo, channel, lotIds),
                paymentRecordMapper.selectPage(orderNo, channel, lotIds,
                        pageQuery.getOffset(), pageQuery.getLimit()));
    }

    /**
     * 订单收款：App 在线支付与后台人工确认收款共用。
     * 仅已出场且未支付的订单可收款，重复支付按幂等处理。
     */
    @Transactional
    public ParkingOrder pay(String orderNo, String channel) {
        ParkingOrder order = orderMapper.findByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if ("PAID".equals(order.getPayStatus())) {
            return order;
        }
        if (order.getExitTime() == null) {
            throw new BusinessException("车辆尚未出场，暂不能支付");
        }
        String payChannel = StringUtils.hasText(channel) ? channel.trim().toUpperCase(Locale.ROOT) : "CASH";
        BigDecimal amount = order.getPayAmount() == null ? BigDecimal.ZERO : order.getPayAmount();
        LocalDateTime payTime = LocalDateTime.now();

        int updated = orderMapper.markPaid(orderNo, payChannel, payTime, amount);
        if (updated == 0) {
            // 并发下已被其他请求收款，直接返回最新状态
            return orderMapper.findByOrderNo(orderNo);
        }
        if (amount.compareTo(BigDecimal.ZERO) > 0) {
            PaymentRecord record = new PaymentRecord();
            record.setOrderNo(orderNo);
            record.setTransactionNo("PAY" + System.currentTimeMillis()
                    + UUID.randomUUID().toString().substring(0, 4).toUpperCase(Locale.ROOT));
            record.setChannel(payChannel);
            record.setAmount(amount);
            record.setStatus("SUCCESS");
            record.setNotifyTime(payTime);
            record.setRawData("订单结算收款");
            paymentRecordMapper.insert(record);
        }
        return orderMapper.findByOrderNo(orderNo);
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
