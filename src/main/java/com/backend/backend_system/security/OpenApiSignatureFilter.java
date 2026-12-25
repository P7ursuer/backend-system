package com.backend.backend_system.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 开放接口（/api/open/**）签名校验。
 *
 * 设备与第三方系统调用前需按约定生成签名：
 *   stringToSign = METHOD \n PATH \n CANONICAL_QUERY \n TIMESTAMP \n NONCE \n SHA256_HEX(BODY)
 *   signature    = HMAC-SHA256(secret, stringToSign) 的十六进制小写
 * 请求头：X-Open-Timestamp（毫秒）、X-Open-Nonce（一次性随机串）、X-Open-Signature。
 *
 * 时间戳超出容忍窗口或 nonce 重复都会被拒绝，防止重放攻击。
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class OpenApiSignatureFilter extends OncePerRequestFilter {

    private static final String PATH_PREFIX = "/api/open/";
    private static final String HEADER_TIMESTAMP = "X-Open-Timestamp";
    private static final String HEADER_NONCE = "X-Open-Nonce";
    private static final String HEADER_SIGNATURE = "X-Open-Signature";
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final int NONCE_CACHE_LIMIT = 4096;

    @Value("${open.api.signature.enabled:true}")
    private boolean enabled;

    @Value("${open.api.secret:}")
    private String secret;

    @Value("${open.api.tolerance-seconds:300}")
    private long toleranceSeconds;

    private final Map<String, Long> nonceCache = new ConcurrentHashMap<>();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!enabled) {
            return true;
        }
        String uri = request.getRequestURI();
        return uri == null || !uri.contains(PATH_PREFIX);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        byte[] body = StreamUtils.copyToByteArray(request.getInputStream());
        if (!StringUtils.hasText(secret)) {
            // 未配置密钥时按拒绝处理（fail closed），避免开放接口裸奔
            log.error("开放接口签名已启用但未配置 open.api.secret，拒绝请求：{}", request.getRequestURI());
            reject(response, "开放接口未配置签名密钥");
            return;
        }
        String timestamp = request.getHeader(HEADER_TIMESTAMP);
        String nonce = request.getHeader(HEADER_NONCE);
        String signature = request.getHeader(HEADER_SIGNATURE);
        if (!StringUtils.hasText(timestamp) || !StringUtils.hasText(nonce) || !StringUtils.hasText(signature)) {
            reject(response, "缺少签名头");
            return;
        }
        long requestTime;
        try {
            requestTime = Long.parseLong(timestamp.trim());
        } catch (NumberFormatException e) {
            reject(response, "签名时间戳格式不正确");
            return;
        }
        long toleranceMillis = Math.max(1, toleranceSeconds) * 1000L;
        if (Math.abs(System.currentTimeMillis() - requestTime) > toleranceMillis) {
            reject(response, "签名已过期，请检查设备时间");
            return;
        }
        if (nonce.length() > 64 || !registerNonce(nonce)) {
            reject(response, "签名 nonce 重复或非法");
            return;
        }
        String expected = sign(request.getMethod(), request.getRequestURI(), request.getQueryString(),
                timestamp.trim(), nonce, body);
        if (!constantTimeEquals(expected, normalizeSignature(signature))) {
            log.warn("开放接口签名校验失败 uri={} nonce={}", request.getRequestURI(), nonce);
            reject(response, "签名校验失败");
            return;
        }
        filterChain.doFilter(new CachedBodyRequest(request, body), response);
    }

    /** nonce 去重：同一 nonce 在容忍窗口内只允许使用一次 */
    private boolean registerNonce(String nonce) {
        long now = System.currentTimeMillis();
        if (nonceCache.size() > NONCE_CACHE_LIMIT) {
            long expireBefore = now - Math.max(1, toleranceSeconds) * 2000L;
            nonceCache.entrySet().removeIf(entry -> entry.getValue() < expireBefore);
        }
        return nonceCache.putIfAbsent(nonce, now) == null;
    }

    private String sign(String method, String uri, String query, String timestamp,
                        String nonce, byte[] body) {
        String canonicalQuery = canonicalQuery(query);
        String stringToSign = method + "\n" + uri + "\n" + canonicalQuery + "\n"
                + timestamp + "\n" + nonce + "\n" + sha256Hex(body);
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            return toHex(mac.doFinal(stringToSign.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("开放接口签名计算失败", e);
        }
    }

    /** 查询参数按字典序拼接，保证客户端与服务端口径一致 */
    private String canonicalQuery(String query) {
        if (!StringUtils.hasText(query)) {
            return "";
        }
        return Arrays.stream(query.split("&"))
                .filter(StringUtils::hasText)
                .sorted()
                .collect(Collectors.joining("&"));
    }

    private String sha256Hex(byte[] body) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return toHex(digest.digest(body == null ? new byte[0] : body));
        } catch (Exception e) {
            throw new IllegalStateException("请求体摘要计算失败", e);
        }
    }

    private String toHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            builder.append(Character.forDigit((b >> 4) & 0xF, 16));
            builder.append(Character.forDigit(b & 0xF, 16));
        }
        return builder.toString();
    }

    private String normalizeSignature(String signature) {
        String value = signature.trim().toLowerCase();
        return value.startsWith("sha256=") ? value.substring(7) : value;
    }

    private boolean constantTimeEquals(String expected, String actual) {
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8));
    }

    private void reject(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        String body = "{\"error\":\"" + message + "\",\"errorCode\":\"OPEN_API_UNAUTHORIZED\"}";
        response.getWriter().write(body);
    }

    /** 请求体已被过滤器读取，包装后供后续链路重复读取 */
    private static final class CachedBodyRequest extends HttpServletRequestWrapper {

        private final byte[] body;

        private CachedBodyRequest(HttpServletRequest request, byte[] body) {
            super(request);
            this.body = body == null ? new byte[0] : body;
        }

        @Override
        public ServletInputStream getInputStream() {
            ByteArrayInputStream input = new ByteArrayInputStream(body);
            return new ServletInputStream() {
                @Override
                public boolean isFinished() {
                    return input.available() == 0;
                }

                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setReadListener(ReadListener listener) {
                    throw new UnsupportedOperationException("异步读取暂不支持");
                }

                @Override
                public int read() {
                    return input.read();
                }
            };
        }

        @Override
        public BufferedReader getReader() {
            return new BufferedReader(new InputStreamReader(getInputStream(), StandardCharsets.UTF_8));
        }
    }
}
