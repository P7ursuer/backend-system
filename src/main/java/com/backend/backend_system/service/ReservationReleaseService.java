package com.backend.backend_system.service;

import com.backend.backend_system.entity.AppNotice;
import com.backend.backend_system.entity.ParkingSpace;
import com.backend.backend_system.entity.SpaceReservation;
import com.backend.backend_system.mapper.AppNoticeMapper;
import com.backend.backend_system.mapper.ParkingSpaceMapper;
import com.backend.backend_system.mapper.SpaceReservationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 过期预约释放：状态改为 EXPIRED 的同时把车位从 RESERVED / OCCUPIED 放回 FREE。
 *
 * 覆盖两种脏数据场景：
 * 1. ACTIVE 预约到期未到场 —— 释放 RESERVED 车位；
 * 2. ARRIVED 但从未确认入场（没有出入记录、没有订单）—— 释放被占住的 OCCUPIED 车位。
 *
 * 所有需要「过期即释放」的入口（定时任务、状态轮询、登录、预约、取消）都调用这里，
 * 避免只改预约状态而让车位长期停留占用，进而被唯一索引占死。
 */
@Service
@RequiredArgsConstructor
public class ReservationReleaseService {

    private final SpaceReservationMapper reservationMapper;
    private final ParkingSpaceMapper spaceMapper;
    private final AppNoticeMapper noticeMapper;

    @Transactional
    public int releaseExpired() {
        int released = 0;

        List<SpaceReservation> expiredActive = reservationMapper.selectExpiredActive();
        int expired = reservationMapper.expireActive();
        for (SpaceReservation reservation : expiredActive) {
            releaseSpace(reservation, "RESERVED");
            notifyExpired(reservation, "预约已超时释放", "预约超时未到场，车位已释放");
        }
        released += expired;

        // 已点「已到达」但从未确认入场：既没有入场记录也没有订单，车位不能一直被占住
        List<SpaceReservation> expiredArrived = reservationMapper.selectExpiredArrivedWithoutEntry();
        int arrivedExpired = reservationMapper.expireArrivedWithoutEntry();
        for (SpaceReservation reservation : expiredArrived) {
            releaseSpace(reservation, "OCCUPIED");
            notifyExpired(reservation, "预约已超时释放", "到达后未确认入场，超时车位已自动释放");
        }
        released += arrivedExpired;

        return released;
    }

    private void releaseSpace(SpaceReservation reservation, String expectedStatus) {
        Long spaceId = reservation.getSpaceId();
        if (spaceId == null) {
            return;
        }
        ParkingSpace space = spaceMapper.findById(spaceId);
        if (space != null && expectedStatus.equals(space.getStatus())) {
            spaceMapper.updateStatus(spaceId, "FREE", null);
        }
    }

    /** 站内消息：预约过期通知，同一预约只写一条 */
    private void notifyExpired(SpaceReservation reservation, String title, String content) {
        if (reservation.getUserId() == null) {
            return;
        }
        try {
            if (noticeMapper.countByRelated(reservation.getUserId(), "RESERVATION_EXPIRED",
                    reservation.getId()) > 0) {
                return;
            }
            AppNotice notice = new AppNotice();
            notice.setUserId(reservation.getUserId());
            notice.setNoticeType("RESERVATION_EXPIRED");
            notice.setTitle(title);
            notice.setContent(content + "：" + safe(reservation.getLotName()) + " "
                    + safe(reservation.getFloorName()) + " " + safe(reservation.getSpaceNo()));
            notice.setRelatedNo(reservation.getId());
            noticeMapper.insert(notice);
        } catch (RuntimeException ignored) {
            // 通知失败不影响车位释放
        }
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
