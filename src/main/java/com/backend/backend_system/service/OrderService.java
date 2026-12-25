package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.dto.OrderCreateRequest;
import com.backend.backend_system.entity.ExceptionRecord;
import com.backend.backend_system.entity.FeeRule;
import com.backend.backend_system.entity.ParkingOrder;
import com.backend.backend_system.entity.ParkingSpace;
import com.backend.backend_system.entity.Vehicle;
import com.backend.backend_system.entity.VehicleAccessRecord;
import com.backend.backend_system.mapper.ExceptionRecordMapper;
import com.backend.backend_system.mapper.FeeRuleMapper;
import com.backend.backend_system.mapper.ParkingOrderMapper;
import com.backend.backend_system.mapper.ParkingSpaceMapper;
import com.backend.backend_system.mapper.VehicleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    /** 预缴后允许直接离场的宽限时长（分钟）：超出宽限且金额不足时需补缴差额 */
    private static final int PREPAY_GRACE_MINUTES = 15;

    private final ParkingOrderMapper orderMapper;
    private final FeeRuleMapper feeRuleMapper;
    private final VehicleMapper vehicleMapper;
    private final MonthlyCardService monthlyCardService;
    private final ParkingSpaceMapper parkingSpaceMapper;
    private final DataScopeService dataScopeService;
    private final ExceptionRecordMapper exceptionRecordMapper;
    private final FeeCalculator feeCalculator;

    public PageResult<ParkingOrder> page(String plateNo, String payStatus, Long lotId, PageQuery pageQuery) {
        java.util.List<Long> lotIds = dataScopeService.lotIds();
        return PageResult.of(orderMapper.count(plateNo, payStatus, lotId, lotIds),
                orderMapper.selectPage(plateNo, payStatus, lotId, lotIds,
                        pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public ParkingOrder detail(Long id) {
        return orderMapper.findById(id);
    }

    public ParkingOrder getByOrderNo(String orderNo) {
        return orderMapper.findByOrderNo(orderNo);
    }

    /**
     * 生成临停订单（进出场自动计费）
     */
    public ParkingOrder create(OrderCreateRequest request) {
        if (request.getEntranceTime() == null || request.getExitTime() == null) {
            throw new BusinessException("入场/出场时间不能为空");
        }
        LocalDateTime entrance = request.getEntranceTime();
        LocalDateTime exit = request.getExitTime();
        if (!exit.isAfter(entrance)) {
            throw new BusinessException("出场时间必须晚于入场时间");
        }

        String category = request.getVehicleCategory() == null ? "TEMP" : request.getVehicleCategory();
        FeeRule rule = feeRuleMapper.findByLotAndCategory(request.getLotId(), category);
        if (rule == null) {
            throw new BusinessException("该车场未配置计费规则");
        }

        long minutes = (long) Math.ceil(Duration.between(entrance, exit).toSeconds() / 60.0);
        BigDecimal fee = feeCalculator.calculate(rule, entrance, exit);

        ParkingOrder order = new ParkingOrder();
        order.setOrderNo(generateOrderNo());
        order.setLotId(request.getLotId());
        order.setPlateNo(request.getPlateNo());
        Vehicle vehicle = vehicleMapper.findByPlate(request.getPlateNo());
        if (vehicle != null) {
            order.setVehicleId(vehicle.getId());
        }
        order.setEntranceTime(entrance);
        order.setExitTime(exit);
        order.setParkingMinutes((int) minutes);
        order.setFeeAmount(fee);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setPayAmount(fee);
        order.setPayStatus("UNPAID");
        order.setRemark(request.getRemark());
        orderMapper.insert(order);
        return order;
    }

    /**
     * 补录订单（无入场记录场景兜底计费）
     */
    public ParkingOrder supplement(OrderCreateRequest request) {
        String remark = request.getRemark() == null ? "人工补录" : request.getRemark() + "(人工补录)";
        request.setRemark(remark);
        return create(request);
    }

    /**
     * 场端进场：为该车牌在对应车场生成待结算订单。
     * 同一车牌同一车场已有未出场订单时不重复建单，避免设备重复上报。
     */
    @Transactional
    public ParkingOrder createOnEntrance(VehicleAccessRecord record) {
        if (record == null || record.getLotId() == null || !StringUtils.hasText(record.getPlateNo())) {
            return null;
        }
        String plateNo = normalizePlate(record.getPlateNo());
        ParkingOrder open = orderMapper.findOpenByPlateAndLot(plateNo, record.getLotId());
        if (open != null) {
            return open;
        }

        ParkingOrder order = new ParkingOrder();
        order.setOrderNo(generateOrderNo());
        order.setLotId(record.getLotId());
        order.setPlateNo(plateNo);
        Vehicle vehicle = vehicleMapper.findByPlate(plateNo);
        if (vehicle != null) {
            order.setVehicleId(vehicle.getId());
        }
        order.setEntranceTime(record.getPassTime() == null ? LocalDateTime.now() : record.getPassTime());
        order.setParkingMinutes(0);
        order.setFeeAmount(BigDecimal.ZERO);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setPayAmount(BigDecimal.ZERO);
        order.setPayStatus("UNPAID");
        order.setEntranceRecordId(record.getId());
        order.setRemark("场端进场自动生成");
        orderMapper.insert(order);
        return order;
    }

    /**
     * 场端出场：按进场时间结算订单；月卡与免费时长内自动完成支付。
     * 计费规则优先级：月卡 > 车辆档案中的车类规则 > 临停（TEMP）规则。
     * 未配置任何计费规则时不自动放行，留为待支付并生成异常记录，交由后台人工补录。
     */
    @Transactional
    public ParkingOrder settleOnExit(VehicleAccessRecord record) {
        if (record == null || record.getLotId() == null || !StringUtils.hasText(record.getPlateNo())) {
            return null;
        }
        String plateNo = normalizePlate(record.getPlateNo());
        ParkingOrder order = orderMapper.findOpenByPlateAndLot(plateNo, record.getLotId());
        if (order == null) {
            return null;
        }

        LocalDateTime exitTime = record.getPassTime() == null ? LocalDateTime.now() : record.getPassTime();
        LocalDateTime entranceTime = order.getEntranceTime() == null ? exitTime : order.getEntranceTime();
        if (exitTime.isBefore(entranceTime)) {
            exitTime = entranceTime;
        }
        long minutes = (long) Math.ceil(Duration.between(entranceTime, exitTime).toSeconds() / 60.0);

        boolean monthly = monthlyCardService.covers(plateNo, record.getLotId());
        FeeRule rule = monthly ? null : resolveFeeRule(plateNo, record.getLotId());
        BigDecimal fee = monthly || rule == null
                ? BigDecimal.ZERO : feeCalculator.calculate(rule, entranceTime, exitTime);
        BigDecimal discount = nvl(order.getDiscountAmount());
        BigDecimal due = fee.subtract(discount).max(BigDecimal.ZERO);
        // 出场前预缴：订单在未出场时已被置为 PAID，payAmount 记录实际预缴金额
        boolean prepaid = "PAID".equals(order.getPayStatus()) && order.getExitTime() == null;
        BigDecimal prepaidAmount = prepaid ? nvl(order.getPayAmount()) : BigDecimal.ZERO;

        order.setExitTime(exitTime);
        order.setParkingMinutes((int) minutes);
        order.setFeeAmount(fee);
        order.setExitDeviceId(record.getDeviceId());

        if (monthly) {
            order.setDiscountAmount(BigDecimal.ZERO);
            order.setPayAmount(BigDecimal.ZERO);
            order.setPayStatus("PAID");
            order.setPayChannel("MONTHLY");
            order.setPayTime(exitTime);
            order.setRemark("月卡有效期内自动放行");
        } else if (rule == null) {
            // 未配置计费规则：不再默认免费放行，保留待支付并生成异常记录交由人工补录
            order.setDiscountAmount(discount);
            order.setPayAmount(due);
            order.setPayStatus("UNPAID");
            order.setPayChannel(null);
            order.setPayTime(null);
            order.setRemark("未配置计费规则，待人工补录");
            reportMissingRule(record, order);
        } else if (prepaid) {
            boolean withinGrace = order.getPayTime() != null
                    && Duration.between(order.getPayTime(), exitTime).toMinutes() <= PREPAY_GRACE_MINUTES;
            if (prepaidAmount.compareTo(due) >= 0) {
                order.setDiscountAmount(discount);
                order.setPayAmount(prepaidAmount);
                order.setPayStatus("PAID");
                order.setRemark("出场前已预缴，直接放行");
            } else if (withinGrace) {
                // 预缴后限时离场：差额按优惠处理，不再补缴
                order.setDiscountAmount(discount.add(due.subtract(prepaidAmount)));
                order.setPayAmount(prepaidAmount);
                order.setPayStatus("PAID");
                order.setRemark("预缴后限时离场，差额减免");
            } else {
                order.setDiscountAmount(discount);
                order.setPayAmount(due.subtract(prepaidAmount));
                order.setPayStatus("UNPAID");
                order.setPayChannel(null);
                order.setPayTime(null);
                order.setRemark("超出预缴金额，需补缴差额");
            }
        } else if (fee.compareTo(BigDecimal.ZERO) <= 0) {
            order.setDiscountAmount(BigDecimal.ZERO);
            order.setPayAmount(BigDecimal.ZERO);
            order.setPayStatus("PAID");
            order.setPayChannel(null);
            order.setPayTime(exitTime);
            order.setRemark("免费时长内出场");
        } else {
            order.setDiscountAmount(discount);
            order.setPayAmount(due);
            order.setPayStatus("UNPAID");
            order.setPayChannel(null);
            order.setPayTime(null);
            order.setRemark("场端出场自动结算，待支付");
        }
        orderMapper.updateSettled(order);
        releaseSpace(plateNo, record.getLotId());
        return order;
    }

    /** 车类规则优先：车辆档案登记了车类且该车类配置了规则时使用，否则回落到临停规则 */
    private FeeRule resolveFeeRule(String plateNo, Long lotId) {
        Vehicle vehicle = vehicleMapper.findByPlate(plateNo);
        if (vehicle != null && StringUtils.hasText(vehicle.getVehicleCategory())
                && !"TEMP".equals(vehicle.getVehicleCategory())) {
            FeeRule rule = feeRuleMapper.findByLotAndCategory(lotId, vehicle.getVehicleCategory());
            if (rule != null) {
                return rule;
            }
        }
        return feeRuleMapper.findByLotAndCategory(lotId, "TEMP");
    }

    /** 未配置计费规则时写入异常记录，供后台「异常处理」跟进补录 */
    private void reportMissingRule(VehicleAccessRecord record, ParkingOrder order) {
        try {
            ExceptionRecord exception = new ExceptionRecord();
            exception.setLotId(record.getLotId());
            exception.setPlateNo(order.getPlateNo());
            exception.setExceptionType("OTHER");
            exception.setDescription("未配置计费规则，订单待人工补录");
            exception.setHandleStatus("PENDING");
            exception.setOrderNo(order.getOrderNo());
            exceptionRecordMapper.insert(exception);
        } catch (RuntimeException e) {
            log.warn("写入计费规则缺失异常失败 plate={} lotId={}", order.getPlateNo(), record.getLotId(), e);
        }
    }

    /** 出场后释放该车牌占用的车位 */
    private void releaseSpace(String plateNo, Long lotId) {
        ParkingSpace space = parkingSpaceMapper.selectByOccupiedPlate(plateNo);
        if (space != null && Objects.equals(space.getLotId(), lotId) && "OCCUPIED".equals(space.getStatus())) {
            parkingSpaceMapper.updateStatus(space.getId(), "FREE", null);
        }
    }

    private String normalizePlate(String plateNo) {
        return plateNo.replaceAll("\\s+", "").toUpperCase();
    }

    /**
     * 后台减免：仅未支付订单可调整优惠金额，实付 = 应付 - 减免。
     */
    @Transactional
    public ParkingOrder applyDiscount(Long id, BigDecimal amount, String reason) {
        ParkingOrder order = orderMapper.findById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!"UNPAID".equals(order.getPayStatus())) {
            throw new BusinessException("仅未支付订单可减免");
        }
        BigDecimal fee = nvl(order.getFeeAmount());
        BigDecimal discount = amount == null ? BigDecimal.ZERO : amount.setScale(2, java.math.RoundingMode.HALF_UP);
        if (discount.compareTo(BigDecimal.ZERO) < 0 || discount.compareTo(fee) > 0) {
            throw new BusinessException("减免金额需在 0 到应付金额之间");
        }
        BigDecimal payAmount = fee.subtract(discount);
        String remark = StringUtils.hasText(reason) ? reason.trim() : "后台减免";
        if (orderMapper.updateDiscount(id, discount, payAmount, remark) == 0) {
            throw new BusinessException("订单状态已变化，请刷新后重试");
        }
        return orderMapper.findById(id);
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String generateOrderNo() {
        return "PO" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
}
