package com.backend.backend_system.controller;

import com.backend.backend_system.dto.app.*;
import com.backend.backend_system.service.AppConfigService;
import com.backend.backend_system.service.AppMobileService;
import com.backend.backend_system.service.ReservationReleaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 移动端（Android 泊车通）接口。
 *
 * 与后台管理接口不同，这里直接返回业务 JSON（不包 Result），并统一使用
 * {error, code, errorCode} 作为错误结构，便于客户端解析。
 */
@RestController
@RequestMapping("/api/app")
@RequiredArgsConstructor
public class AppMobileController {

    private final AppMobileService appMobileService;
    private final AppConfigService appConfigService;
    private final ReservationReleaseService releaseService;

    @PostMapping("/auth/sms-code")
    public AppSmsCodeResponse smsCode(@Valid @RequestBody AppSmsCodeRequest request) {
        return appMobileService.issueSmsCode(request.getPhone());
    }

    /** 图形验证码：注册时使用 */
    @GetMapping("/auth/captcha")
    public AppCaptchaResponse captcha() {
        return appMobileService.issueCaptcha();
    }

    /** 账号密码注册（成功后直接返回登录令牌） */
    @PostMapping("/auth/register")
    public AppLoginResponse register(@Valid @RequestBody AppRegisterRequest request) {
        return appMobileService.register(request);
    }

    /** 账号密码登录 */
    @PostMapping("/auth/login-password")
    public AppLoginResponse loginWithPassword(@Valid @RequestBody AppPasswordLoginRequest request) {
        return appMobileService.loginWithPassword(request);
    }

    @PostMapping("/auth/login")
    public AppLoginResponse login(@Valid @RequestBody AppLoginRequest request) {
        return appMobileService.login(request);
    }

    @PostMapping("/auth/logout")
    public void logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        appMobileService.logout(authorization);
    }

    /**
     * 配置包：车场、楼层、车位几何、路网、设施、信标。
     * 客户端带上本地 rev，版本一致时返回 full=false 的空包。
     */
    @GetMapping("/bootstrap")
    public AppBootstrapResponse bootstrap(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(value = "rev", required = false) Long rev) {
        appMobileService.optionalUserId(authorization);
        return appConfigService.bootstrap(rev);
    }

    /**
     * 状态包：仅车位状态，支持 If-None-Match → 304。
     */
    @GetMapping("/status")
    public ResponseEntity<AppStatusResponse> status(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "If-None-Match", required = false) String ifNoneMatch) {
        Long userId = appMobileService.optionalUserId(authorization);
        // 轮询前先释放过期预约，保证 5 秒内把车位状态纠正为 FREE，且 ETag 计算基于释放后的数据
        releaseService.releaseExpired();
        String etag = appConfigService.statusFingerprint();
        if (etagMatches(ifNoneMatch, etag)) {
            return ResponseEntity.status(HttpStatus.NOT_MODIFIED).eTag(etag).build();
        }
        return ResponseEntity.ok().eTag(etag).body(appConfigService.status(userId));
    }

    /** 兼容带/不带引号、W/ 前缀与空白差异 */
    private boolean etagMatches(String requestEtag, String currentEtag) {
        if (requestEtag == null || currentEtag == null) {
            return false;
        }
        return normalizeEtag(requestEtag).equals(normalizeEtag(currentEtag));
    }

    private String normalizeEtag(String value) {
        return value.replace("W/", "").replace("\"", "").trim();
    }

    @GetMapping("/me")
    public Map<String, Object> me(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        return appMobileService.me(authorization);
    }

    /** 车场、楼层、车位状态与我的预约一次性下发（旧版客户端兼容接口） */
    @GetMapping("/snapshot")
    public AppSnapshotResponse snapshot(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        return appMobileService.snapshot(authorization);
    }

    @PostMapping("/reservations")
    public AppReservationDto reserve(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody AppReserveRequest request) {
        return appMobileService.reserve(authorization, request);
    }

    @DeleteMapping("/reservations/{id}")
    public AppReservationDto cancel(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable String id) {
        return appMobileService.cancel(authorization, id);
    }

    @PostMapping("/reservations/{id}/arrive")
    public AppReservationDto arrive(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable String id) {
        return appMobileService.arrive(authorization, id);
    }

    /**
     * 确认入场：车主到达预约车位后提交车牌，后台写入一条人工进出记录（IN）并自动生成停车订单。
     * 同一预约重复提交不会重复写入场记录。
     */
    @PostMapping("/reservations/{id}/entry")
    public AppEntryResult entry(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable String id,
            @RequestBody(required = false) Map<String, String> body) {
        String plateNo = body == null ? null : body.get("plateNo");
        return appMobileService.enterParking(authorization, id, plateNo);
    }

    /** 我的绑定车牌 */
    @GetMapping("/vehicles")
    public java.util.List<AppVehicleDto> vehicles(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        return appMobileService.vehicles(authorization);
    }

    /** 绑定车牌（一个车牌只能绑定一个账号） */
    @PostMapping("/vehicles")
    public AppVehicleDto bindVehicle(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody(required = false) Map<String, String> body) {
        String plateNo = body == null ? null : body.get("plateNo");
        return appMobileService.bindVehicle(authorization, plateNo);
    }

    /** 解绑车牌：删除默认车牌后自动把剩余第一个设为默认 */
    @DeleteMapping("/vehicles/{id}")
    public void unbindVehicle(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id) {
        appMobileService.unbindVehicle(authorization, id);
    }

    // ---------------------------------------------------------------- 我的月卡

    /** 我的月卡列表 + 开卡价格 */
    @GetMapping("/monthly-cards")
    public Map<String, Object> monthlyCards(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        Map<String, Object> data = new java.util.LinkedHashMap<>();
        data.put("cards", appMobileService.monthlyCards(authorization));
        data.put("prices", appMobileService.monthlyCardPrices());
        return data;
    }

    /** 自助开卡：cardType=MONTH/YEAR */
    @PostMapping("/monthly-cards")
    public AppMonthlyCardDto openMonthlyCard(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody(required = false) Map<String, String> body) {
        String plateNo = body == null ? null : body.get("plateNo");
        String cardType = body == null ? null : body.get("cardType");
        return appMobileService.openMonthlyCard(authorization, plateNo, cardType);
    }

    /** 自助续费一个周期 */
    @PostMapping("/monthly-cards/{id}/renew")
    public AppMonthlyCardDto renewMonthlyCard(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id) {
        return appMobileService.renewMonthlyCard(authorization, id);
    }

    /** 开启/关闭自动续费 */
    @PostMapping("/monthly-cards/{id}/auto-renew")
    public AppMonthlyCardDto autoRenew(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Object> body) {
        boolean enabled = body != null && Boolean.parseBoolean(String.valueOf(body.get("enabled")));
        return appMobileService.setMonthlyCardAutoRenew(authorization, id, enabled);
    }

    // ---------------------------------------------------------------- 反向寻车 / 预缴

    /** 车辆当前是否在场及停放车位（反向寻车） */
    @GetMapping("/parking/current")
    public AppCurrentParkingDto currentParking(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam String plateNo) {
        return appMobileService.currentParking(authorization, plateNo);
    }

    /** 出场前费用试算 */
    @GetMapping("/orders/{orderNo}/quote")
    public AppFeeQuoteDto quote(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable String orderNo) {
        return appMobileService.quoteFee(authorization, orderNo);
    }

    /** 出场前预缴 */
    @PostMapping("/orders/{orderNo}/prepay")
    public AppOrderDto prepay(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable String orderNo,
            @RequestBody(required = false) Map<String, String> body) {
        String channel = body == null ? null : body.get("channel");
        return appMobileService.prepay(authorization, orderNo, channel);
    }

    // ---------------------------------------------------------------- 站内消息

    @GetMapping("/notices")
    public Map<String, Object> notices(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        return appMobileService.notices(authorization);
    }

    @PostMapping("/notices/{id}/read")
    public void readNotice(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id) {
        appMobileService.readNotice(authorization, id);
    }

    @PostMapping("/notices/read-all")
    public void readAllNotices(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        appMobileService.readAllNotices(authorization);
    }

    // ---------------------------------------------------------------- 发票与退款

    @GetMapping("/invoices")
    public java.util.List<AppInvoiceDto> invoices(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        return appMobileService.invoices(authorization);
    }

    /** 申请开票：一个订单只能申请一次 */
    @PostMapping("/invoices")
    public AppInvoiceDto applyInvoice(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody(required = false) Map<String, String> body) {
        return appMobileService.applyInvoice(authorization, body);
    }

    @GetMapping("/refunds")
    public java.util.List<AppRefundDto> refunds(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        return appMobileService.refunds(authorization);
    }

    /** 申请退款：已支付订单，等待后台审批 */
    @PostMapping("/refunds")
    public AppRefundDto applyRefund(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody(required = false) Map<String, String> body) {
        String orderNo = body == null ? null : body.get("orderNo");
        String reason = body == null ? null : body.get("reason");
        return appMobileService.applyRefund(authorization, orderNo, reason);
    }

    /** 停车缴费：按车牌查询最近订单（必须登录且车牌归属当前账号） */
    @GetMapping("/orders")
    public Map<String, Object> orders(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam String plateNo) {
        return appMobileService.orders(authorization, plateNo);
    }

    /** 停车缴费：在线支付已结算订单（必须登录且车牌归属当前账号） */
    @PostMapping("/orders/{orderNo}/pay")
    public AppOrderDto pay(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable String orderNo,
            @RequestBody(required = false) Map<String, String> body) {
        String channel = body == null ? null : body.get("channel");
        return appMobileService.payOrder(authorization, orderNo, channel);
    }
}
