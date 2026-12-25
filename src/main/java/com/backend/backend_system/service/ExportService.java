package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.export.CsvExporter;
import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.dto.AdminReservationDto;
import com.backend.backend_system.dto.ExportQuery;
import com.backend.backend_system.entity.AppUser;
import com.backend.backend_system.entity.MonthlyCard;
import com.backend.backend_system.entity.MonthlyCardRenewRecord;
import com.backend.backend_system.entity.ParkingLot;
import com.backend.backend_system.entity.ParkingOrder;
import com.backend.backend_system.entity.PaymentRecord;
import com.backend.backend_system.entity.RefundRecord;
import com.backend.backend_system.entity.Vehicle;
import com.backend.backend_system.entity.VehicleAccessRecord;
import com.backend.backend_system.mapper.ParkingLotMapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 全站数据导出：复用各模块列表查询（自带车场数据权限），按 CSV 输出。
 */
@Service
@RequiredArgsConstructor
public class ExportService {

    private static final int MAX_ROWS = 5000;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final OrderService orderService;
    private final PaymentService paymentService;
    private final RefundService refundService;
    private final AccessRecordService accessRecordService;
    private final AdminReservationService reservationService;
    private final MonthlyCardService monthlyCardService;
    private final MonthlyCardRenewService monthlyCardRenewService;
    private final AppUserService appUserService;
    private final VehicleService vehicleService;
    private final ParkingLotMapper lotMapper;

    public void export(String type, ExportQuery query, HttpServletResponse response) throws IOException {
        PageQuery pageQuery = new PageQuery();
        pageQuery.setPageNum(1);
        pageQuery.setPageSize(MAX_ROWS);
        switch (type) {
            case "order" -> exportOrders(query, pageQuery, response);
            case "payment" -> exportPayments(query, pageQuery, response);
            case "refund" -> exportRefunds(query, pageQuery, response);
            case "access" -> exportAccess(query, pageQuery, response);
            case "monthly-card" -> exportMonthlyCards(query, pageQuery, response);
            case "monthly-card-renew" -> exportMonthlyCardRenews(query, pageQuery, response);
            case "reservation" -> exportReservations(query, pageQuery, response);
            case "app-user" -> exportAppUsers(query, pageQuery, response);
            case "vehicle" -> exportVehicles(query, pageQuery, response);
            default -> throw new BusinessException("不支持的导出类型：" + type);
        }
    }

    private void exportOrders(ExportQuery query, PageQuery pageQuery, HttpServletResponse response)
            throws IOException {
        List<ParkingOrder> list = orderService.page(query.getPlateNo(), query.getPayStatus(), query.getLotId(),
                pageQuery).getList();
        Map<Long, String> lotNames = lotNames();
        List<List<Object>> rows = new ArrayList<>(list.size());
        for (ParkingOrder order : list) {
            rows.add(List.of(
                    text(order.getOrderNo()),
                    text(lotNames.get(order.getLotId())),
                    text(order.getPlateNo()),
                    time(order.getEntranceTime()),
                    time(order.getExitTime()),
                    text(order.getParkingMinutes()),
                    text(order.getFeeAmount()),
                    text(order.getDiscountAmount()),
                    text(order.getPayAmount()),
                    payStatus(order.getPayStatus()),
                    text(order.getPayChannel()),
                    time(order.getPayTime())));
        }
        CsvExporter.write(response, "停车订单_" + today(), List.of("订单号", "车场", "车牌号", "入场时间", "出场时间",
                "停车时长(分钟)", "应收(元)", "优惠(元)", "实收(元)", "支付状态", "支付渠道", "支付时间"), rows);
    }

    private void exportPayments(ExportQuery query, PageQuery pageQuery, HttpServletResponse response)
            throws IOException {
        List<PaymentRecord> list = paymentService.page(query.getOrderNo(), query.getChannel(), pageQuery).getList();
        List<List<Object>> rows = new ArrayList<>(list.size());
        for (PaymentRecord record : list) {
            rows.add(List.of(
                    text(record.getTransactionNo()),
                    text(record.getOrderNo()),
                    text(record.getChannel()),
                    text(record.getAmount()),
                    text(record.getStatus()),
                    time(record.getNotifyTime())));
        }
        CsvExporter.write(response, "支付流水_" + today(),
                List.of("交易号", "订单号", "支付渠道", "金额(元)", "状态", "回调时间"), rows);
    }

    private void exportRefunds(ExportQuery query, PageQuery pageQuery, HttpServletResponse response)
            throws IOException {
        List<RefundRecord> list = refundService.page(query.getOrderNo(), query.getStatus(), pageQuery).getList();
        List<List<Object>> rows = new ArrayList<>(list.size());
        for (RefundRecord record : list) {
            rows.add(List.of(
                    text(record.getRefundNo()),
                    text(record.getOrderNo()),
                    text(record.getAmount()),
                    text(record.getReason()),
                    refundStatus(record.getStatus()),
                    text(record.getApplyBy()),
                    text(record.getApproveBy()),
                    time(record.getApproveTime())));
        }
        CsvExporter.write(response, "退款记录_" + today(),
                List.of("退款单号", "订单号", "金额(元)", "退款原因", "状态", "申请人", "审批人", "审批时间"), rows);
    }

    private void exportAccess(ExportQuery query, PageQuery pageQuery, HttpServletResponse response)
            throws IOException {
        List<VehicleAccessRecord> list = accessRecordService.page(query.getPlateNo(), query.getEntranceExit(),
                query.getLotId(), pageQuery).getList();
        Map<Long, String> lotNames = lotNames();
        List<List<Object>> rows = new ArrayList<>(list.size());
        for (VehicleAccessRecord record : list) {
            rows.add(List.of(
                    text(lotNames.get(record.getLotId())),
                    text(record.getPlateNo()),
                    text(record.getRecognizePlate()),
                    "IN".equals(record.getEntranceExit()) ? "入场" : "出场",
                    text(record.getDeviceId()),
                    time(record.getPassTime()),
                    record.getIsManual() != null && record.getIsManual() == 1 ? "是" : "否"));
        }
        CsvExporter.write(response, "进出记录_" + today(),
                List.of("车场", "车牌号", "识别车牌", "方向", "设备ID", "通过时间", "人工处理"), rows);
    }

    private void exportMonthlyCards(ExportQuery query, PageQuery pageQuery, HttpServletResponse response)
            throws IOException {
        List<MonthlyCard> list = monthlyCardService.page(query.getPlateNo(), query.getStatus(), pageQuery).getList();
        List<List<Object>> rows = new ArrayList<>(list.size());
        for (MonthlyCard card : list) {
            rows.add(List.of(
                    text(card.getPlateNo()),
                    text(card.getCardType()),
                    text(card.getLotIds()),
                    time(card.getStartTime()),
                    time(card.getEndTime()),
                    text(card.getPrice()),
                    text(card.getStatus()),
                    card.getAutoRenew() != null && card.getAutoRenew() == 1 ? "开启" : "关闭"));
        }
        CsvExporter.write(response, "月租卡_" + today(),
                List.of("车牌号", "卡类型", "适用车场", "生效时间", "到期时间", "金额(元)", "状态", "自动续费"), rows);
    }

    private void exportMonthlyCardRenews(ExportQuery query, PageQuery pageQuery, HttpServletResponse response)
            throws IOException {
        List<MonthlyCardRenewRecord> list =
                monthlyCardRenewService.page(query.getPlateNo(), query.getStatus(), pageQuery).getList();
        List<List<Object>> rows = new ArrayList<>(list.size());
        for (MonthlyCardRenewRecord record : list) {
            rows.add(List.of(
                    text(record.getPlateNo()),
                    text(record.getAmount()),
                    time(record.getPeriodStart()),
                    time(record.getPeriodEnd()),
                    "MANUAL".equals(record.getSource()) ? "人工续费" : "自动续费",
                    "SUCCESS".equals(record.getStatus()) ? "成功" : "失败",
                    text(record.getPayChannel()),
                    text(record.getRemark())));
        }
        CsvExporter.write(response, "月卡续费记录_" + today(),
                List.of("车牌号", "金额(元)", "生效起点", "续费后到期", "来源", "状态", "扣费渠道", "备注"), rows);
    }

    private void exportReservations(ExportQuery query, PageQuery pageQuery, HttpServletResponse response)
            throws IOException {
        List<AdminReservationDto> list = reservationService.page(query.getStatus(), query.getLotId(),
                query.getPhone(), pageQuery).getList();
        List<List<Object>> rows = new ArrayList<>(list.size());
        for (AdminReservationDto item : list) {
            rows.add(List.of(
                    text(item.getId()),
                    text(item.getPhone()),
                    text(item.getNickname()),
                    text(item.getLotName()),
                    text(item.getFloorName()),
                    text(item.getSpaceNo()),
                    reservationStatus(item.getStatus()),
                    time(item.getCreatedAt()),
                    time(item.getExpiresAt()),
                    time(item.getArrivedAt())));
        }
        CsvExporter.write(response, "车位预约_" + today(),
                List.of("预约号", "手机号", "昵称", "车场", "楼层", "车位号", "状态", "创建时间", "到期时间", "到场时间"), rows);
    }

    private void exportAppUsers(ExportQuery query, PageQuery pageQuery, HttpServletResponse response)
            throws IOException {
        List<AppUser> list = appUserService.page(query.getUsername(), query.getPhone(),
                parseStatus(query.getStatus()), pageQuery).getList();
        List<List<Object>> rows = new ArrayList<>(list.size());
        for (AppUser user : list) {
            rows.add(List.of(
                    text(user.getId()),
                    text(user.getUsername()),
                    text(user.getPhone()),
                    text(user.getNickname()),
                    text(user.getLoginMethod()),
                    user.getStatus() != null && user.getStatus() == 0 ? "正常" : "禁用",
                    time(user.getLastLoginTime())));
        }
        CsvExporter.write(response, "车主账号_" + today(),
                List.of("ID", "账号", "手机号", "昵称", "登录方式", "状态", "最近登录"), rows);
    }

    private void exportVehicles(ExportQuery query, PageQuery pageQuery, HttpServletResponse response)
            throws IOException {
        List<Vehicle> list = vehicleService.page(query.getPlateNo(), query.getVehicleCategory(), pageQuery).getList();
        List<List<Object>> rows = new ArrayList<>(list.size());
        for (Vehicle vehicle : list) {
            rows.add(List.of(
                    text(vehicle.getPlateNo()),
                    text(vehicle.getVehicleCategory()),
                    text(vehicle.getVehicleBrand()),
                    text(vehicle.getVehicleColor()),
                    text(vehicle.getOwnerName()),
                    text(vehicle.getOwnerPhone()),
                    vehicle.getStatus() != null && vehicle.getStatus() == 0 ? "正常" : "停用",
                    text(vehicle.getRemark())));
        }
        CsvExporter.write(response, "车辆档案_" + today(),
                List.of("车牌号", "车辆类别", "品牌", "颜色", "车主", "手机号", "状态", "备注"), rows);
    }

    private Map<Long, String> lotNames() {
        Map<Long, String> names = new HashMap<>();
        List<ParkingLot> lots = lotMapper.selectAll(null);
        for (ParkingLot lot : lots) {
            names.put(lot.getId(), lot.getLotName());
        }
        return names;
    }

    private Integer parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(status);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String today() {
        return LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
    }

    private String time(LocalDateTime value) {
        return value == null ? "" : value.format(TIME_FORMAT);
    }

    private String text(Object value) {
        return value == null ? "" : value.toString();
    }

    private String payStatus(String status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case "PAID" -> "已支付";
            case "UNPAID" -> "未支付";
            case "REFUNDED" -> "已退款";
            default -> status;
        };
    }

    private String refundStatus(String status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case "PENDING" -> "待审批";
            case "REFUNDED" -> "已退款";
            case "REJECTED" -> "已驳回";
            default -> status;
        };
    }

    private String reservationStatus(String status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case "ACTIVE" -> "进行中";
            case "ARRIVED" -> "已到场";
            case "CANCELLED" -> "已取消";
            case "EXPIRED" -> "已过期";
            default -> status;
        };
    }
}
