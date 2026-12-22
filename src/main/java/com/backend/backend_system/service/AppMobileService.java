package com.backend.backend_system.service;

import com.backend.backend_system.common.exception.AppApiException;
import com.backend.backend_system.dto.app.*;
import com.backend.backend_system.entity.*;
import com.backend.backend_system.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 移动端（Android 泊车通）业务服务。
 *
 * 后台管理系统负责车场、楼层、车位等基础档案；本服务把它们转换为 App 需要的
 * 「快照 + 预约」接口，车位状态与预约数据与后台管理端共用同一套 MySQL 表。
 */
@Service
@RequiredArgsConstructor
public class AppMobileService {

    /** 演示环境不接入短信网关：验证码固定为 123456 */
    private static final String DEMO_SMS_CODE = "123456";
    private static final int SMS_CODE_TTL_SECONDS = 300;
    private static final int SESSION_TTL_HOURS = 24 * 7;
    /** 预约保留时长：30 分钟，与 App 端一致 */
    private static final int RESERVATION_HOLD_MINUTES = 30;
    private static final int RESERVATION_HISTORY_LIMIT = 100;

    private final AppUserMapper appUserMapper;
    private final AppSessionMapper appSessionMapper;
    private final SpaceReservationMapper reservationMapper;
    private final ParkingLotMapper lotMapper;
    private final ParkingAreaMapper areaMapper;
    private final ParkingSpaceMapper spaceMapper;

    // ---------------------------------------------------------------- 登录鉴权

    public AppSmsCodeResponse issueSmsCode(String phone) {
        requirePhone(phone);
        return new AppSmsCodeResponse(DEMO_SMS_CODE, SMS_CODE_TTL_SECONDS);
    }

    public AppLoginResponse login(AppLoginRequest request) {
        requirePhone(request.getPhone());
        if (!DEMO_SMS_CODE.equals(request.getCode())) {
            throw new AppApiException(401, "验证码不正确（演示验证码为 " + DEMO_SMS_CODE + "）", "INVALID_CODE");
        }
        String method = "WECHAT".equalsIgnoreCase(request.getMethod()) ? "WECHAT" : "PHONE";
        AppUser user = appUserMapper.findByPhone(request.getPhone());
        if (user == null) {
            user = new AppUser();
            user.setPhone(request.getPhone());
            user.setNickname("WECHAT".equals(method) ? "微信用户" : "车主" + request.getPhone().substring(7));
            user.setLoginMethod(method);
            user.setStatus(0);
            appUserMapper.insert(user);
        } else if (!method.equals(user.getLoginMethod())) {
            user.setLoginMethod(method);
            appUserMapper.update(user);
        }

        String token = UUID.randomUUID().toString().replace("-", "");
        AppSession session = new AppSession();
        session.setToken(token);
        session.setUserId(user.getId());
        session.setExpiresAt(LocalDateTime.now().plusHours(SESSION_TTL_HOURS));
        appSessionMapper.deleteExpired();
        appSessionMapper.insert(session);

        return new AppLoginResponse(token, toUserDto(user, System.currentTimeMillis()));
    }

    public void logout(String authorization) {
        String token = extractToken(authorization);
        if (token != null) {
            appSessionMapper.deleteByToken(token);
        }
    }

    /**
     * 解析 Bearer Token 并返回车主；令牌缺失或过期抛 401
     */
    public AppUser requireUser(String authorization) {
        String token = extractToken(authorization);
        if (token == null) {
            throw new AppApiException(401, "请先登录", "UNAUTHORIZED");
        }
        AppSession session = appSessionMapper.findValid(token);
        AppUser user = session == null ? null : appUserMapper.findById(session.getUserId());
        if (user == null) {
            throw new AppApiException(401, "登录已过期，请重新登录", "UNAUTHORIZED");
        }
        return user;
    }

    // ---------------------------------------------------------------- 快照

    public AppSnapshotResponse snapshot(String authorization) {
        String token = extractToken(authorization);
        AppUser viewer = token == null ? null : requireUser(authorization);
        reservationMapper.expireActive();

        List<ParkingLot> lots = lotMapper.selectAppLots();

        Map<Long, Long> reservationOwnerBySpace = reservationMapper.selectAllActive().stream()
                .collect(Collectors.toMap(SpaceReservation::getSpaceId, SpaceReservation::getUserId, (a, b) -> a));

        List<AppSnapshotResponse.Lot> lotDtos = new ArrayList<>();
        for (ParkingLot lot : lots) {
            String lotCode = safeText(lot.getLotCode());
            List<ParkingArea> areas = areaMapper.selectByLotId(lot.getId());
            Map<Long, List<ParkingSpace>> spacesByArea = spaceMapper.selectByLotId(lot.getId()).stream()
                    .filter(s -> s.getAreaId() != null)
                    .collect(Collectors.groupingBy(ParkingSpace::getAreaId));

            List<AppSnapshotResponse.Floor> floors = new ArrayList<>();
            for (ParkingArea area : areas) {
                String floorId = floorCode(area);
                List<AppSnapshotResponse.Spot> spots = spacesByArea.getOrDefault(area.getId(), List.of()).stream()
                        .map(space -> new AppSnapshotResponse.Spot(
                                spotId(lotCode, floorId, space.getSpaceNo()),
                                space.getSpaceNo(),
                                spotStatus(space, reservationOwnerBySpace, viewer)))
                        .toList();
                int freeSpots = (int) spots.stream().filter(s -> "FREE".equals(s.getStatus())).count();
                floors.add(new AppSnapshotResponse.Floor(floorId, floorName(area), spots.size(), freeSpots, spots));
            }

            lotDtos.add(new AppSnapshotResponse.Lot(
                    lotCode,
                    lot.getLotName(),
                    blankToNull(lot.getAddress()),
                    blankToNull(lot.getBusinessHours()),
                    null,
                    null,
                    toDouble(lot.getLongitude()),
                    toDouble(lot.getLatitude()),
                    null,
                    null,
                    floors.isEmpty() ? null : floors.get(0).getId(),
                    floors));
        }

        List<AppReservationDto> reservations = viewer == null
                ? List.of()
                : reservationMapper.selectByUser(viewer.getId(), RESERVATION_HISTORY_LIMIT).stream()
                .map(this::toReservationDto)
                .toList();

        return new AppSnapshotResponse(System.currentTimeMillis(), lotDtos, reservations);
    }

    // ---------------------------------------------------------------- 预约

    public AppReservationDto reserve(String authorization, AppReserveRequest request) {
        AppUser user = requireUser(authorization);
        reservationMapper.expireActive();

        ParkingLot lot = lotMapper.findByCode(request.getLotId());
        if (lot == null) {
            throw new AppApiException(404, "停车场不存在", "LOT_NOT_FOUND");
        }
        ParkingArea area = areaMapper.selectByLotId(lot.getId()).stream()
                .filter(a -> floorCode(a).equals(request.getFloorId()))
                .findFirst()
                .orElseThrow(() -> new AppApiException(404, "楼层不存在", "FLOOR_NOT_FOUND"));

        ParkingSpace space = spaceMapper.selectByAreaAndNo(area.getId(), extractSpaceNo(request.getSpotId()));
        if (space == null) {
            throw new AppApiException(404, "车位不存在", "SPOT_NOT_FOUND");
        }

        SpaceReservation existing = reservationMapper.findActiveByUser(user.getId());
        if (existing != null) {
            if (Objects.equals(existing.getSpaceId(), space.getId())) {
                return toReservationDto(existing);
            }
            throw new AppApiException(409,
                    "您已预约了 " + existing.getFloorName() + " " + existing.getSpaceNo() + "，请先取消原预约",
                    "HAS_ACTIVE_RESERVATION");
        }
        if (reservationMapper.findActiveBySpace(space.getId()) != null || !"FREE".equals(space.getStatus())) {
            throw new AppApiException(409, "车位 " + space.getSpaceNo() + " 刚刚被占用，请选择其他车位", "SPOT_TAKEN");
        }

        LocalDateTime now = LocalDateTime.now();
        SpaceReservation reservation = new SpaceReservation();
        reservation.setId(UUID.randomUUID().toString());
        reservation.setUserId(user.getId());
        reservation.setLotId(lot.getId());
        reservation.setAreaId(area.getId());
        reservation.setSpaceId(space.getId());
        reservation.setLotName(lot.getLotName());
        reservation.setFloorName(floorName(area));
        reservation.setSpaceNo(space.getSpaceNo());
        reservation.setStatus("ACTIVE");
        reservation.setCreatedAt(now);
        reservation.setExpiresAt(now.plusMinutes(RESERVATION_HOLD_MINUTES));
        try {
            reservationMapper.insert(reservation);
        } catch (DuplicateKeyException e) {
            throw new AppApiException(409, "车位刚刚被他人预约，请选择其他车位", "SPOT_TAKEN");
        }
        return toReservationDto(reservation);
    }

    public AppReservationDto cancel(String authorization, String reservationId) {
        AppUser user = requireUser(authorization);
        SpaceReservation reservation = requireOwnedActiveReservation(user, reservationId);
        reservationMapper.updateStatus(reservationId, "CANCELLED", null);
        reservation.setStatus("CANCELLED");
        return toReservationDto(reservation);
    }

    public AppReservationDto arrive(String authorization, String reservationId) {
        AppUser user = requireUser(authorization);
        SpaceReservation reservation = requireOwnedActiveReservation(user, reservationId);
        LocalDateTime now = LocalDateTime.now();
        reservationMapper.updateStatus(reservationId, "ARRIVED", now);
        spaceMapper.updateStatus(reservation.getSpaceId(), "OCCUPIED", null);
        reservation.setStatus("ARRIVED");
        reservation.setArrivedAt(now);
        return toReservationDto(reservation);
    }

    private SpaceReservation requireOwnedActiveReservation(AppUser user, String reservationId) {
        reservationMapper.expireActive();
        SpaceReservation reservation = reservationMapper.findById(reservationId);
        if (reservation == null) {
            throw new AppApiException(404, "预约不存在", "RESERVATION_NOT_FOUND");
        }
        if (!Objects.equals(reservation.getUserId(), user.getId())) {
            throw new AppApiException(403, "无权操作该预约", "FORBIDDEN");
        }
        if (!"ACTIVE".equals(reservation.getStatus())) {
            throw new AppApiException(409, "该预约已结束，无法操作", "RESERVATION_STATE");
        }
        return reservation;
    }

    // ---------------------------------------------------------------- 转换工具

    private AppUserDto toUserDto(AppUser user, long loginAt) {
        return new AppUserDto(user.getPhone(), user.getNickname(), user.getLoginMethod(), loginAt);
    }

    /** 预约记录转换为 App 使用的编码（lot_code / 楼层编码 / 车位主键） */
    private AppReservationDto toReservationDto(SpaceReservation reservation) {
        ParkingLot lot = lotMapper.findById(reservation.getLotId());
        String lotCode = lot == null || !StringUtils.hasText(lot.getLotCode())
                ? String.valueOf(reservation.getLotId())
                : lot.getLotCode();
        ParkingArea area = reservation.getAreaId() == null ? null : areaMapper.findById(reservation.getAreaId());
        String floorId = area == null ? "" : floorCode(area);
        return new AppReservationDto(
                reservation.getId(),
                lotCode,
                reservation.getLotName(),
                floorId,
                reservation.getFloorName(),
                spotId(lotCode, floorId, reservation.getSpaceNo()),
                reservation.getSpaceNo(),
                toMillis(reservation.getCreatedAt()),
                toMillis(reservation.getExpiresAt()),
                reservation.getStatus());
    }

    /** App 端无「故障」状态，FAULT / RESERVED 统一按不可选展示 */
    private String spotStatus(ParkingSpace space, Map<Long, Long> ownerBySpace, AppUser viewer) {
        Long ownerId = ownerBySpace.get(space.getId());
        if (ownerId != null) {
            return viewer != null && Objects.equals(ownerId, viewer.getId()) ? "RESERVED_MINE" : "RESERVED_OTHER";
        }
        return switch (space.getStatus() == null ? "" : space.getStatus()) {
            case "FREE" -> "FREE";
            case "RESERVED" -> "RESERVED_OTHER";
            default -> "OCCUPIED";
        };
    }

    /** 楼层对外编码：优先 area_code，其次 floor_no，最后主键 */
    private String floorCode(ParkingArea area) {
        if (StringUtils.hasText(area.getAreaCode())) {
            return area.getAreaCode();
        }
        if (StringUtils.hasText(area.getFloorNo())) {
            return area.getFloorNo();
        }
        return String.valueOf(area.getId());
    }

    private String floorName(ParkingArea area) {
        if (StringUtils.hasText(area.getAreaName())) {
            return area.getAreaName();
        }
        return floorCode(area);
    }

    /** 与 App 本地室内地图的车位主键保持一致：lotCode_floorCode_spaceNo */
    private String spotId(String lotCode, String floorId, String spaceNo) {
        return safeText(lotCode) + "_" + safeText(floorId) + "_" + safeText(spaceNo);
    }

    /** 从 gaoke_B1_A01 中取出车位编号 A01 */
    private String extractSpaceNo(String spotId) {
        int index = spotId == null ? -1 : spotId.lastIndexOf('_');
        return index >= 0 ? spotId.substring(index + 1) : spotId;
    }

    private void requirePhone(String phone) {
        if (phone == null || !phone.matches("^1\\d{10}$")) {
            throw new AppApiException(400, "请输入正确的 11 位手机号", "INVALID_PHONE");
        }
    }

    private String extractToken(String authorization) {
        if (!StringUtils.hasText(authorization)) {
            return null;
        }
        String token = authorization.startsWith("Bearer") ? authorization.substring(6) : authorization;
        token = token.trim();
        return token.isEmpty() ? null : token;
    }

    private long toMillis(LocalDateTime time) {
        return time == null ? 0L : time.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    private Double toDouble(BigDecimal value) {
        return value == null ? null : value.doubleValue();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value : null;
    }

    private String safeText(String value) {
        return value == null ? "" : value;
    }
}
