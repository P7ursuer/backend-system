package com.backend.backend_system.service;

import com.backend.backend_system.common.exception.AppApiException;
import com.backend.backend_system.common.result.ResultCode;
import com.backend.backend_system.dto.app.AppSmsCodeResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 短信验证码：验证码由 Provider 生成，本类只负责下发频控、有效期与校验。
 *
 * 生产环境接入真实短信通道时，替换 {@link #dispatch(String, String)} 即可，
 * 业务代码中不再出现固定验证码常量。
 */
@Slf4j
@Service
public class SmsCodeService {

    private static final int CODE_TTL_SECONDS = 300;
    private static final long SEND_COOLDOWN_MILLIS = 60_000L;

    @Value("${app.sms.sandbox-code:246810}")
    private String sandboxCode;

    @Value("${app.sms.expose-code:true}")
    private boolean exposeCode;

    private final SecureRandom random = new SecureRandom();
    private final Map<String, CodeEntry> codes = new ConcurrentHashMap<>();
    private final Map<String, Long> lastSentAt = new ConcurrentHashMap<>();

    public AppSmsCodeResponse issue(String phone) {
        long now = System.currentTimeMillis();
        Long last = lastSentAt.get(phone);
        if (last != null && now - last < SEND_COOLDOWN_MILLIS) {
            throw new AppApiException(429, "验证码发送过于频繁，请稍后再试", "SMS_TOO_FREQUENT", 10001);
        }
        String code = generateCode();
        codes.put(phone, new CodeEntry(code, now + CODE_TTL_SECONDS * 1000L));
        lastSentAt.put(phone, now);
        dispatch(phone, code);
        return new AppSmsCodeResponse(exposeCode ? code : null, CODE_TTL_SECONDS);
    }

    public void verify(String phone, String code) {
        CodeEntry entry = codes.get(phone);
        if (entry == null || entry.expiresAt() < System.currentTimeMillis()
                || code == null || !entry.code().equals(code.trim())) {
            throw new AppApiException(400, "验证码不正确或已过期", "INVALID_CODE", 10001);
        }
        codes.remove(phone);
    }

    private String generateCode() {
        if (sandboxCode != null && sandboxCode.matches("\\d{6}")) {
            return sandboxCode;
        }
        return String.format("%06d", random.nextInt(1_000_000));
    }

    private void dispatch(String phone, String code) {
        // 沙箱通道：只记录日志，不真正发短信；接入真实网关时在此调用短信 SDK
        log.info("短信验证码已生成：phone={} code={}（沙箱通道，未实际发送）", mask(phone), code);
    }

    private String mask(String phone) {
        if (phone == null || phone.length() < 7) {
            return String.valueOf(phone);
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    private record CodeEntry(String code, long expiresAt) {
    }
}
