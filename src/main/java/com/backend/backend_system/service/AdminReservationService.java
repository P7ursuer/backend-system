package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.dto.AdminReservationDto;
import com.backend.backend_system.entity.ParkingSpace;
import com.backend.backend_system.entity.SpaceReservation;
import com.backend.backend_system.entity.SysOperLog;
import com.backend.backend_system.mapper.ParkingSpaceMapper;
import com.backend.backend_system.mapper.SpaceReservationMapper;
import com.backend.backend_system.mapper.SysOperLogMapper;
import com.backend.backend_system.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 管理端车位预约：可观测 + 可干预。
 */
@Service
@RequiredArgsConstructor
public class AdminReservationService {

    private final SpaceReservationMapper reservationMapper;
    private final ParkingSpaceMapper spaceMapper;
    private final SysOperLogMapper operLogMapper;

    public PageResult<AdminReservationDto> page(String status, Long lotId, String phone, PageQuery pageQuery) {
        return PageResult.of(reservationMapper.countAdmin(status, lotId, phone),
                reservationMapper.selectAdminPage(status, lotId, phone, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    /**
     * 强制取消：预约置 CANCELLED，车位若处于 RESERVED 则释放为 FREE，并写操作日志。
     */
    @Transactional
    public void forceCancel(String id) {
        SpaceReservation reservation = reservationMapper.findById(id);
        if (reservation == null) {
            throw new BusinessException("预约不存在");
        }
        if (!"ACTIVE".equals(reservation.getStatus())) {
            throw new BusinessException("该预约已结束，无需取消");
        }
        reservationMapper.updateStatus(id, "CANCELLED", null);

        ParkingSpace space = spaceMapper.findById(reservation.getSpaceId());
        if (space != null && "RESERVED".equals(space.getStatus())) {
            spaceMapper.updateStatus(space.getId(), "FREE", null);
        }

        SysOperLog operLog = new SysOperLog();
        operLog.setTitle("强制取消车位预约");
        operLog.setBusinessType("RESERVATION_CANCEL");
        operLog.setMethod("AdminReservationService.forceCancel");
        operLog.setRequestMethod("POST");
        operLog.setOperName(SecurityUtils.getUsername());
        operLog.setOperUrl("/api/reservation/" + id + "/cancel");
        operLog.setOperParam("reservationId=" + id);
        operLog.setStatus(0);
        operLogMapper.insert(operLog);
    }
}
