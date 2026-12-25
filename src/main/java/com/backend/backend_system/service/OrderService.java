package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.dto.OrderCreateRequest;
import com.backend.backend_system.entity.FeeRule;
import com.backend.backend_system.entity.ParkingOrder;
import com.backend.backend_system.entity.ParkingSpace;
import com.backend.backend_system.entity.Vehicle;
import com.backend.backend_system.entity.VehicleAccessRecord;
import com.backend.backend_system.mapper.FeeRuleMapper;
import com.backend.backend_system.mapper.ParkingOrderMapper;
import com.backend.backend_system.mapper.ParkingSpaceMapper;
import com.backend.backend_system.mapper.VehicleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final ParkingOrderMapper orderMapper;
    private final FeeRuleMapper feeRuleMapper;
    private final VehicleMapper vehicleMapper;
    private final MonthlyCardService monthlyCardService;
    private final ParkingSpaceMapper parkingSpaceMapper;
    private final DataScopeService dataScopeService;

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
        BigDecimal fee = calculateFee(rule, minutes);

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
     * 无入场订单时不自动补建，交由「异常处理 / 人工补录」流程处理。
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
        FeeRule rule = monthly ? null : feeRuleMapper.findByLotAndCategory(record.getLotId(), "TEMP");
        BigDecimal fee = monthly || rule == null ? BigDecimal.ZERO : calculateFee(rule, minutes);

        order.setExitTime(exitTime);
        order.setParkingMinutes((int) minutes);
        order.setFeeAmount(fee);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setPayAmount(fee);
        order.setExitDeviceId(record.getDeviceId());

        if (monthly) {
            order.setPayStatus("PAID");
            order.setPayChannel("MONTHLY");
            order.setPayTime(exitTime);
            order.setRemark("月卡有效期内自动放行");
        } else if (fee.compareTo(BigDecimal.ZERO) <= 0) {
            order.setPayStatus("PAID");
            order.setPayChannel(null);
            order.setPayTime(exitTime);
            order.setRemark(rule == null ? "未配置计费规则，按免费放行" : "免费时长内出场");
        } else {
            order.setPayStatus("UNPAID");
            order.setPayChannel(null);
            order.setPayTime(null);
            order.setRemark("场端出场自动结算，待支付");
        }
        orderMapper.updateSettled(order);
        releaseSpace(plateNo, record.getLotId());
        return order;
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

    private String generateOrderNo() {
        return "PO" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    /**
     * 计费计算：免费时长 -> 首时段 -> 续时段 -> 封顶
     */
    public BigDecimal calculateFee(FeeRule rule, long minutes) {
        if (rule == null || minutes <= rule.getFreeMinutes()) {
            return BigDecimal.ZERO;
        }
        BigDecimal fee = rule.getFirstPeriodPrice() == null ? BigDecimal.ZERO : rule.getFirstPeriodPrice();
        long remaining = minutes - rule.getFreeMinutes() - rule.getFirstPeriodMinutes();
        if (remaining > 0) {
            long units = (long) Math.ceil((double) remaining / rule.getUnitPeriodMinutes());
            fee = fee.add(rule.getUnitPeriodPrice().multiply(BigDecimal.valueOf(units)));
        }
        if (rule.getDailyCap() != null && rule.getDailyCap().compareTo(BigDecimal.ZERO) > 0
                && fee.compareTo(rule.getDailyCap()) > 0) {
            fee = rule.getDailyCap();
        }
        return fee;
    }
}
