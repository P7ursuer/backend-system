package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.dto.OrderCreateRequest;
import com.backend.backend_system.entity.FeeRule;
import com.backend.backend_system.entity.ParkingOrder;
import com.backend.backend_system.entity.Vehicle;
import com.backend.backend_system.mapper.FeeRuleMapper;
import com.backend.backend_system.mapper.ParkingOrderMapper;
import com.backend.backend_system.mapper.VehicleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final ParkingOrderMapper orderMapper;
    private final FeeRuleMapper feeRuleMapper;
    private final VehicleMapper vehicleMapper;

    public PageResult<ParkingOrder> page(String plateNo, String payStatus, Long lotId, PageQuery pageQuery) {
        return PageResult.of(orderMapper.count(plateNo, payStatus, lotId),
                orderMapper.selectPage(plateNo, payStatus, lotId, pageQuery.getOffset(), pageQuery.getLimit()));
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
