package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.ParkingOrder;
import com.backend.backend_system.entity.VehicleAccessRecord;
import com.backend.backend_system.mapper.VehicleAccessRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AccessRecordService {

    private final VehicleAccessRecordMapper accessRecordMapper;
    private final OrderService orderService;
    private final DataScopeService dataScopeService;

    /**
     * 后台人工确认出场：按订单车牌补一条出场记录并结算，等价于道闸的 OUT 上报。
     * 未出场的订单才能操作，重复点击会被拦截。
     */
    @Transactional
    public ParkingOrder checkOut(Long orderId) {
        ParkingOrder order = orderService.detail(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getExitTime() != null) {
            throw new BusinessException("该订单已出场，无需重复操作");
        }
        VehicleAccessRecord record = new VehicleAccessRecord();
        record.setLotId(order.getLotId());
        record.setPlateNo(order.getPlateNo());
        record.setRecognizePlate(order.getPlateNo());
        record.setEntranceExit("OUT");
        record.setPassTime(LocalDateTime.now());
        record.setIsManual(1);
        report(record);
        return orderService.detail(orderId);
    }

    /**
     * 场端上报进出记录：写入记录后自动建单（进场）或结算（出场）。
     */
    @Transactional
    public void report(VehicleAccessRecord record) {
        if (record.getLotId() == null || !StringUtils.hasText(record.getPlateNo())
                || !StringUtils.hasText(record.getEntranceExit())) {
            throw new BusinessException("车场、车牌与进出方向不能为空");
        }
        if (record.getPassTime() == null) {
            record.setPassTime(LocalDateTime.now());
        }
        if (record.getIsManual() == null) {
            record.setIsManual(0);
        }
        if (StringUtils.hasText(record.getPlateNo())) {
            record.setPlateNo(record.getPlateNo().replaceAll("\\s+", "").toUpperCase(Locale.ROOT));
        }
        if (!StringUtils.hasText(record.getRecognizePlate())) {
            record.setRecognizePlate(record.getPlateNo());
        }
        accessRecordMapper.insert(record);

        String direction = record.getEntranceExit() == null
                ? "" : record.getEntranceExit().toUpperCase(Locale.ROOT);
        if ("IN".equals(direction)) {
            orderService.createOnEntrance(record);
        } else if ("OUT".equals(direction)) {
            orderService.settleOnExit(record);
        }
    }

    public PageResult<VehicleAccessRecord> page(String plateNo, String entranceExit, Long lotId, PageQuery pageQuery) {
        java.util.List<Long> lotIds = dataScopeService.lotIds();
        return PageResult.of(accessRecordMapper.count(plateNo, entranceExit, lotId, lotIds),
                accessRecordMapper.selectPage(plateNo, entranceExit, lotId, lotIds,
                        pageQuery.getOffset(), pageQuery.getLimit()));
    }

    /**
     * 人工纠错：修正识别错误的车牌
     */
    public void correct(Long id, String plateNo) {
        accessRecordMapper.correct(id, plateNo, plateNo);
    }
}
