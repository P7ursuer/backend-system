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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRecordMapper paymentRecordMapper;
    private final ParkingOrderMapper orderMapper;
    private final DataScopeService dataScopeService;

    /**
     * 在线支付沙箱开关：开启时 App 支付直接置为已支付（仅用于演示/联调）；
     * 生产必须关闭，由支付渠道异步回调确认收款。
     */
    @Value("${payment.sandbox.enabled:true}")
    private boolean sandboxEnabled;

    public boolean isSandboxEnabled() {
        return sandboxEnabled;
    }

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
     * App 在线支付：仅在沙箱模式下允许直接完成收款。
     * 生产环境关闭沙箱后，App 只能走支付渠道下单，由渠道回调写入支付结果。
     */
    @Transactional
    public ParkingOrder payFromApp(String orderNo, String channel) {
        if (!sandboxEnabled) {
            throw new BusinessException("在线支付通道未开通，请到人工窗口或使用其他渠道缴费");
        }
        return pay(orderNo, channel);
    }

    /**
     * 出场前预缴：车辆仍在场内时按预估费用先收款，订单置为已支付，
     * 出场结算时按实际时长比对，差额补缴或按宽限减免。
     */
    @Transactional
    public ParkingOrder prepay(String orderNo, String channel, BigDecimal amount) {
        ParkingOrder order = orderMapper.findByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if ("PAID".equals(order.getPayStatus())) {
            return order;
        }
        if (order.getExitTime() != null) {
            throw new BusinessException("车辆已出场，请直接支付停车账单");
        }
        String payChannel = StringUtils.hasText(channel) ? channel.trim().toUpperCase(Locale.ROOT) : "WECHAT";
        BigDecimal payAmount = amount == null ? BigDecimal.ZERO : amount.setScale(2, RoundingMode.HALF_UP);
        LocalDateTime payTime = LocalDateTime.now();

        int updated = orderMapper.markPaid(orderNo, payChannel, payTime, payAmount);
        if (updated == 0) {
            return orderMapper.findByOrderNo(orderNo);
        }
        if (payAmount.compareTo(BigDecimal.ZERO) > 0) {
            PaymentRecord record = new PaymentRecord();
            record.setOrderNo(orderNo);
            record.setTransactionNo("PRE" + System.currentTimeMillis()
                    + UUID.randomUUID().toString().substring(0, 4).toUpperCase(Locale.ROOT));
            record.setChannel(payChannel);
            record.setAmount(payAmount);
            record.setStatus("SUCCESS");
            record.setNotifyTime(payTime);
            record.setRawData("App 出场前预缴");
            paymentRecordMapper.insert(record);
        }
        return orderMapper.findByOrderNo(orderNo);
    }

    /**
     * 支付回调：金额一律以服务端订单应付金额为准，流水号做幂等，重复回调不重复记账。
     */
    @Transactional
    public void callback(PaymentCallbackRequest request) {
        if (request == null || !StringUtils.hasText(request.getOrderNo())) {
            throw new BusinessException("回调缺少订单号");
        }
        ParkingOrder order = orderMapper.findByOrderNo(request.getOrderNo());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if ("PAID".equals(order.getPayStatus())) {
            return;
        }
        String transactionNo = request.getTransactionNo();
        if (!StringUtils.hasText(transactionNo)) {
            throw new BusinessException("回调缺少第三方流水号");
        }
        if (paymentRecordMapper.countSuccessByTransactionNo(transactionNo) > 0) {
            // 同一渠道流水已入账，幂等返回
            return;
        }
        // 金额以订单应付为准，忽略回调方传入的金额，避免被篡改为低价成交
        BigDecimal amount = order.getPayAmount() == null ? BigDecimal.ZERO : order.getPayAmount();
        LocalDateTime payTime = LocalDateTime.now();
        String channel = StringUtils.hasText(request.getChannel()) ? request.getChannel() : "UNKNOWN";

        PaymentRecord record = new PaymentRecord();
        record.setOrderNo(order.getOrderNo());
        record.setTransactionNo(transactionNo);
        record.setChannel(channel);
        record.setAmount(amount);
        record.setStatus("SUCCESS");
        record.setNotifyTime(payTime);
        record.setRawData("支付渠道回调");
        paymentRecordMapper.insert(record);

        orderMapper.markPaid(order.getOrderNo(), channel, payTime, amount);
    }
}
