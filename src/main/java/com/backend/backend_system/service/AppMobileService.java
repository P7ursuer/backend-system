package com.backend.backend_system.service;

import com.backend.backend_system.common.exception.AppApiException;
import com.backend.backend_system.common.result.ResultCode;
import com.backend.backend_system.dto.app.*;
import com.backend.backend_system.entity.*;
import com.backend.backend_system.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

    private static final int SESSION_TTL_HOURS = 24 * 7;

    private static final int RESERVATION_HISTORY_LIMIT = 100;

    /** 账号：4-20 位，字母开头，可含数字与下划线 */
    private static final String USERNAME_PATTERN = "^[A-Za-z][A-Za-z0-9_]{3,19}$";

    /** 密码：8-16 位，至少同时包含字母与数字 */
    private static final String PASSWORD_PATTERN = "^(?=.*[A-Za-z])(?=.*\\d).{8,16}$";

    /** 预约保留时长（分钟），由 app.reservation.hold-minutes 配置 */
    @Value("${app.reservation.hold-minutes:30}")
    private int reservationHoldMinutes;

    private final AppUserMapper appUserMapper;
    private final AppSessionMapper appSessionMapper;
    private final SpaceReservationMapper reservationMapper;
    private final ParkingLotMapper lotMapper;
    private final ParkingAreaMapper areaMapper;
    private final ParkingSpaceMapper spaceMapper;
    private final ParkingOrderMapper orderMapper;
    private final SmsCodeService smsCodeService;
    private final ReservationReleaseService releaseService;
    private final PaymentService paymentService;
    private final AccessRecordService accessRecordService;
    private final PasswordEncoder passwordEncoder;
    private final CaptchaService captchaService;

    /** App 端可用的在线支付渠道 */
    private static final Set<String> APP_PAY_CHANNELS = Set.of("WECHAT", "ALIPAY");

    // ---------------------------------------------------------------- 登录鉴权

    public AppSmsCodeResponse issueSmsCode(String phone) {
        requirePhone(phone);
        return smsCodeService.issue(phone);
    }

    public AppLoginResponse login(AppLoginRequest request) {
        requirePhone(request.getPhone());
        smsCodeService.verify(request.getPhone(), request.getCode());
        String method = "WECHAT".equalsIgnoreCase(request.getMethod()) ? "WECHAT" : "PHONE";
        AppUser user = appUserMapper.findByPhone(request.getPhone());
        if (user == null) {
            user = new AppUser();
            user.setPhone(request.getPhone());
            user.setNickname("WECHAT".equals(method) ? "微信用户" : "车主" + request.getPhone().substring(7));
            user.setLoginMethod(method);
            user.setStatus(0);
            appUserMapper.insert(user);
        } else {
            if (user.getStatus() != null && user.getStatus() == 1) {
                throw new AppApiException(403, "账号已被停用，请联系停车场运营方", "USER_DISABLED",
                        ResultCode.NO_PERMISSION.getCode());
            }
            if (!method.equals(user.getLoginMethod())) {
                user.setLoginMethod(method);
                appUserMapper.update(user);
            }
        }
        appUserMapper.touchLogin(user.getId());
        return new AppLoginResponse(createSession(user), toUserDto(user, System.currentTimeMillis()));
    }

    /** 图形验证码：注册前获取，一次性校验 */
    public AppCaptchaResponse issueCaptcha() {
        return captchaService.issue();
    }

    /** 账号密码注册，成功后直接建立会话并返回令牌 */
    public AppLoginResponse register(AppRegisterRequest request) {
        String username = request.getUsername() == null ? "" : request.getUsername().trim();
        if (!username.matches(USERNAME_PATTERN)) {
            throw new AppApiException(400, "账号需为 4-20 位，字母开头，可含数字或下划线", "INVALID_USERNAME");
        }
        String password = request.getPassword() == null ? "" : request.getPassword();
        if (!password.matches(PASSWORD_PATTERN)) {
            throw new AppApiException(400, "密码需为 8-16 位，且同时包含字母和数字", "INVALID_PASSWORD");
        }
        if (!Boolean.TRUE.equals(request.getAgreed())) {
            throw new AppApiException(400, "请先阅读并同意《用户协议》与《隐私政策》", "AGREEMENT_REQUIRED");
        }
        captchaService.verify(request.getCaptchaKey(), request.getCaptchaCode());

        if (appUserMapper.findByUsername(username) != null) {
            throw new AppApiException(409, "该账号已被注册，请更换账号", "USERNAME_EXISTS");
        }
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(username);
        user.setLoginMethod("ACCOUNT");
        user.setStatus(0);
        try {
            appUserMapper.insert(user);
        } catch (DuplicateKeyException e) {
            throw new AppApiException(409, "该账号已被注册，请更换账号", "USERNAME_EXISTS");
        }
        appUserMapper.touchLogin(user.getId());
        return new AppLoginResponse(createSession(user), toUserDto(user, System.currentTimeMillis()));
    }

    /** 账号密码登录 */
    public AppLoginResponse loginWithPassword(AppPasswordLoginRequest request) {
        String username = request.getUsername() == null ? "" : request.getUsername().trim();
        String rawPassword = request.getPassword() == null ? "" : request.getPassword();
        AppUser user = username.isEmpty() ? null : appUserMapper.findByUsername(username);
        if (user == null || !StringUtils.hasText(user.getPassword())
                || !passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new AppApiException(401, "账号或密码错误", "INVALID_CREDENTIALS",
                    ResultCode.UNAUTHORIZED.getCode());
        }
        requireEnabled(user);
        appUserMapper.touchLogin(user.getId());
        return new AppLoginResponse(createSession(user), toUserDto(user, System.currentTimeMillis()));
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
        if (user.getStatus() != null && user.getStatus() == 1) {
            throw new AppApiException(403, "账号已被停用，请联系停车场运营方", "USER_DISABLED",
                    ResultCode.NO_PERMISSION.getCode());
        }
        return user;
    }

    // ---------------------------------------------------------------- 快照

    public AppSnapshotResponse snapshot(String authorization) {
        String token = extractToken(authorization);
        AppUser viewer = token == null ? null : requireUser(authorization);
        releaseService.releaseExpired();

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
                    blankToNull(lot.getPriceDescription()),
                    splitTags(lot.getTags()),
                    toDouble(lot.getLongitude()),
                    toDouble(lot.getLatitude()),
                    blankToNull(lot.getEntranceName()),
                    lot.getGeoFenceMeters() == null ? 50 : lot.getGeoFenceMeters(),
                    StringUtils.hasText(lot.getEntryFloorId())
                            ? lot.getEntryFloorId()
                            : (floors.isEmpty() ? null : floors.get(0).getId()),
                    lot.getNavEnabled() != null && lot.getNavEnabled() == 1,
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
        releaseService.releaseExpired();

        ParkingLot lot = lotMapper.findByCode(request.getLotId());
        if (lot == null) {
            throw new AppApiException(404, "停车场不存在", "LOT_NOT_FOUND", ResultCode.SPOT_NOT_RESERVABLE.getCode());
        }
        if (lot.getStatus() != null && lot.getStatus() != 0) {
            throw new AppApiException(409, "车场已停用，暂不可预约", "LOT_DISABLED", ResultCode.LOT_DISABLED.getCode());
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
                    "HAS_ACTIVE_RESERVATION", ResultCode.HAS_ACTIVE_RESERVATION.getCode());
        }
        if (reservationMapper.findActiveBySpace(space.getId()) != null || !"FREE".equals(space.getStatus())) {
            throw new AppApiException(409, "车位 " + space.getSpaceNo() + " 刚刚被占用，请选择其他车位", "SPOT_TAKEN",
                    ResultCode.SPOT_OCCUPIED.getCode());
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
        reservation.setExpiresAt(now.plusMinutes(reservationHoldMinutes));
        try {
            reservationMapper.insert(reservation);
        } catch (DuplicateKeyException e) {
            throw new AppApiException(409, "车位刚刚被他人预约，请选择其他车位", "SPOT_TAKEN",
                    ResultCode.SPOT_OCCUPIED.getCode());
        }
        spaceMapper.updateStatus(space.getId(), "RESERVED", null);
        return toReservationDto(reservation);
    }

    /** 当前车主信息与有效预约 */
    public Map<String, Object> me(String authorization) {
        AppUser user = requireUser(authorization);
        releaseService.releaseExpired();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user", toUserDto(user, System.currentTimeMillis()));
        data.put("reservations", reservationMapper.selectByUser(user.getId(), RESERVATION_HISTORY_LIMIT).stream()
                .map(this::toReservationDto)
                .toList());
        return data;
    }

    /** 状态包等只读接口解析车主 id；令牌无效时返回 null */
    public Long optionalUserId(String authorization) {
        String token = extractToken(authorization);
        if (token == null) {
            return null;
        }
        AppSession session = appSessionMapper.findValid(token);
        if (session == null) {
            return null;
        }
        AppUser user = appUserMapper.findById(session.getUserId());
        return user != null && (user.getStatus() == null || user.getStatus() == 0) ? user.getId() : null;
    }

    public AppReservationDto cancel(String authorization, String reservationId) {
        AppUser user = requireUser(authorization);
        SpaceReservation reservation = requireOwnedActiveReservation(user, reservationId);
        reservationMapper.updateStatus(reservationId, "CANCELLED", null);
        reservation.setStatus("CANCELLED");
        ParkingSpace space = spaceMapper.findById(reservation.getSpaceId());
        if (space != null && "RESERVED".equals(space.getStatus())) {
            spaceMapper.updateStatus(space.getId(), "FREE", null);
        }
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

    /**
     * 确认入场：车主到达预约车位后确认，写入一条人工进出记录（IN）并自动生成停车订单。
     * 同一预约只生成一次记录；该车牌在本车场已有未出场订单时直接复用，不重复写入场记录。
     */
    @Transactional
    public AppEntryResult enterParking(String authorization, String reservationId, String plateNo) {
        AppUser user = requireUser(authorization);
        String plate = normalizePlate(plateNo);
        SpaceReservation reservation = reservationMapper.findById(reservationId);
        if (reservation == null) {
            throw new AppApiException(404, "预约不存在", "RESERVATION_NOT_FOUND");
        }
        if (!Objects.equals(reservation.getUserId(), user.getId())) {
            throw new AppApiException(403, "无权操作该预约", "FORBIDDEN");
        }
        if ("CANCELLED".equals(reservation.getStatus()) || "EXPIRED".equals(reservation.getStatus())) {
            throw new AppApiException(409, "该预约已结束，无法确认入场", "RESERVATION_STATE");
        }
        if (reservation.getLotId() == null) {
            throw new AppApiException(409, "预约缺少车场信息，无法确认入场", "LOT_MISSING");
        }

        if (reservation.getEntryRecordId() != null) {
            // 已确认过入场，直接返回当时的订单，保证重复点击不会重复建单
            ParkingOrder open = orderMapper.findOpenByPlateAndLot(
                    reservation.getEntryPlateNo(), reservation.getLotId());
            return toEntryResult(reservation, open);
        }

        ParkingOrder order = orderMapper.findOpenByPlateAndLot(plate, reservation.getLotId());
        Long recordId = null;
        if (order == null) {
            VehicleAccessRecord record = new VehicleAccessRecord();
            record.setLotId(reservation.getLotId());
            record.setPlateNo(plate);
            record.setRecognizePlate(plate);
            record.setEntranceExit("IN");
            record.setPassTime(LocalDateTime.now());
            record.setIsManual(1);
            accessRecordService.report(record);
            recordId = record.getId();
            order = orderMapper.findOpenByPlateAndLot(plate, reservation.getLotId());
        }

        reservationMapper.markEntered(reservationId, plate, recordId, LocalDateTime.now());
        spaceMapper.updateStatus(reservation.getSpaceId(), "OCCUPIED", plate);
        reservation.setStatus("ARRIVED");
        reservation.setEntryPlateNo(plate);
        return toEntryResult(reservation, order);
    }

    private AppEntryResult toEntryResult(SpaceReservation reservation, ParkingOrder order) {
        ParkingLot lot = reservation.getLotId() == null ? null : lotMapper.findById(reservation.getLotId());
        String lotCode = lot == null || !StringUtils.hasText(lot.getLotCode())
                ? (reservation.getLotId() == null ? "" : String.valueOf(reservation.getLotId()))
                : lot.getLotCode();
        String lotName = lot == null ? reservation.getLotName() : lot.getLotName();
        String plate = order == null ? reservation.getEntryPlateNo() : order.getPlateNo();
        return new AppEntryResult(
                reservation.getId(),
                reservation.getStatus(),
                plate,
                lotCode,
                lotName,
                reservation.getSpaceNo(),
                order == null ? null : order.getOrderNo(),
                order == null ? null : order.getPayStatus(),
                order == null || order.getEntranceTime() == null
                        ? System.currentTimeMillis()
                        : toMillis(order.getEntranceTime()));
    }

    private SpaceReservation requireOwnedActiveReservation(AppUser user, String reservationId) {
        releaseService.releaseExpired();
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

    // ---------------------------------------------------------------- 订单与缴费

    /** 按车牌查询最近订单，供 App 缴费页展示 */
    public Map<String, Object> orders(String plateNo) {
        String plate = normalizePlate(plateNo);
        List<AppOrderDto> orders = orderMapper.selectRecentByPlate(plate, 50).stream()
                .map(this::toOrderDto)
                .toList();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("plateNo", plate);
        data.put("orders", orders);
        return data;
    }

    /** App 在线支付：仅支持微信/支付宝，已结算未支付订单可直接收款 */
    public AppOrderDto payOrder(String orderNo, String channel) {
        String payChannel = StringUtils.hasText(channel) ? channel.trim().toUpperCase() : "WECHAT";
        if (!APP_PAY_CHANNELS.contains(payChannel)) {
            throw new AppApiException(400, "不支持的支付渠道", "INVALID_PAY_CHANNEL");
        }
        if (!StringUtils.hasText(orderNo)) {
            throw new AppApiException(400, "订单号不能为空", "ORDER_NO_REQUIRED");
        }
        // 提前给出 App 能直接展示的文案，避免落到 PaymentService 的通用业务异常（App 端会显示成"服务器内部错误"）
        ParkingOrder order = orderMapper.findByOrderNo(orderNo);
        if (order == null) {
            throw new AppApiException(404, "订单不存在，请确认车牌与订单号", "ORDER_NOT_FOUND");
        }
        if (!"PAID".equals(order.getPayStatus()) && order.getExitTime() == null) {
            throw new AppApiException(409, "车辆尚未出场，出场结算后才能缴纳停车费", "ORDER_NOT_SETTLED");
        }
        return toOrderDto(paymentService.pay(orderNo, payChannel));
    }

    private AppOrderDto toOrderDto(ParkingOrder order) {
        ParkingLot lot = order.getLotId() == null ? null : lotMapper.findById(order.getLotId());
        String lotCode = lot == null || !StringUtils.hasText(lot.getLotCode())
                ? (order.getLotId() == null ? "" : String.valueOf(order.getLotId()))
                : lot.getLotCode();
        return new AppOrderDto(
                order.getOrderNo(),
                lotCode,
                lot == null ? null : lot.getLotName(),
                order.getPlateNo(),
                toMillis(order.getEntranceTime()),
                order.getExitTime() == null ? null : toMillis(order.getExitTime()),
                order.getParkingMinutes() == null ? 0 : order.getParkingMinutes(),
                order.getFeeAmount(),
                order.getPayAmount(),
                order.getPayStatus(),
                order.getPayChannel(),
                order.getPayTime() == null ? null : toMillis(order.getPayTime()),
                order.getExitTime() != null);
    }

    private String normalizePlate(String plateNo) {
        if (!StringUtils.hasText(plateNo)) {
            throw new AppApiException(400, "请输入车牌号", "PLATE_REQUIRED");
        }
        String plate = plateNo.replaceAll("\\s+", "").toUpperCase();
        if (plate.length() < 4 || plate.length() > 12) {
            throw new AppApiException(400, "请输入正确的车牌号", "INVALID_PLATE");
        }
        return plate;
    }

    // ---------------------------------------------------------------- 转换工具

    private AppUserDto toUserDto(AppUser user, long loginAt) {
        return new AppUserDto(user.getUsername(), user.getPhone(), user.getNickname(),
                user.getLoginMethod(), loginAt);
    }

    /** 创建登录会话，返回 Bearer Token */
    private String createSession(AppUser user) {
        String token = UUID.randomUUID().toString().replace("-", "");
        AppSession session = new AppSession();
        session.setToken(token);
        session.setUserId(user.getId());
        session.setExpiresAt(LocalDateTime.now().plusHours(SESSION_TTL_HOURS));
        appSessionMapper.deleteExpired();
        appSessionMapper.insert(session);
        return token;
    }

    private void requireEnabled(AppUser user) {
        if (user.getStatus() != null && user.getStatus() == 1) {
            throw new AppApiException(403, "账号已被停用，请联系停车场运营方", "USER_DISABLED",
                    ResultCode.NO_PERMISSION.getCode());
        }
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

    /** 车场标签以竖线分隔存储，下发为数组 */
    private List<String> splitTags(String tags) {
        if (!StringUtils.hasText(tags)) {
            return null;
        }
        return Arrays.stream(tags.split("\\|"))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .toList();
    }

    private String safeText(String value) {
        return value == null ? "" : value;
    }
}
