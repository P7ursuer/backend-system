package com.backend.backend_system.service;

import com.backend.backend_system.entity.ParkingSpace;
import com.backend.backend_system.entity.SpaceReservation;
import com.backend.backend_system.mapper.ParkingSpaceMapper;
import com.backend.backend_system.mapper.SpaceReservationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 过期预约释放：状态改为 EXPIRED 的同时把车位从 RESERVED 放回 FREE。
 *
 * 所有需要「过期即释放」的入口（定时任务、状态轮询、登录、预约、取消）都调用这里，
 * 避免只改预约状态而让车位长期停留在 RESERVED，进而被唯一索引占死。
 */
@Service
@RequiredArgsConstructor
public class ReservationReleaseService {

    private final SpaceReservationMapper reservationMapper;
    private final ParkingSpaceMapper spaceMapper;

    @Transactional
    public int releaseExpired() {
        List<Long> spaceIds = reservationMapper.selectExpiredActive().stream()
                .map(SpaceReservation::getSpaceId)
                .toList();
        int expired = reservationMapper.expireActive();
        if (expired == 0) {
            return 0;
        }
        for (Long spaceId : spaceIds) {
            if (spaceId == null) {
                continue;
            }
            ParkingSpace space = spaceMapper.findById(spaceId);
            if (space != null && "RESERVED".equals(space.getStatus())) {
                spaceMapper.updateStatus(spaceId, "FREE", null);
            }
        }
        return expired;
    }
}
