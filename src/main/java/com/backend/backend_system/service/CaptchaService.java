package com.backend.backend_system.service;

import com.backend.backend_system.common.exception.AppApiException;
import com.backend.backend_system.common.result.ResultCode;
import com.backend.backend_system.dto.app.AppCaptchaResponse;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 图形验证码：服务端绘制 PNG 图片，客户端只拿到图片与一次性 key。
 *
 * 验证码保存在内存中，2 分钟有效且校验一次即失效；多实例部署时需替换为 Redis。
 */
@Service
public class CaptchaService {

    private static final int TTL_SECONDS = 120;
    private static final int WIDTH = 120;
    private static final int HEIGHT = 40;
    private static final char[] POOL = "ABCDEFGHJKMNPQRSTUVWXYZ23456789".toCharArray();

    private final SecureRandom random = new SecureRandom();
    private final Map<String, CaptchaEntry> codes = new ConcurrentHashMap<>();

    public AppCaptchaResponse issue() {
        purgeExpired();
        String code = generateCode();
        String key = UUID.randomUUID().toString().replace("-", "");
        codes.put(key, new CaptchaEntry(code, System.currentTimeMillis() + TTL_SECONDS * 1000L));
        return new AppCaptchaResponse(key, "data:image/png;base64," + render(code), TTL_SECONDS);
    }

    /** 校验并立即销毁，防止同一验证码重复使用 */
    public void verify(String key, String code) {
        CaptchaEntry entry = key == null || key.isBlank() ? null : codes.remove(key);
        if (entry == null
                || entry.expiresAt() < System.currentTimeMillis()
                || code == null
                || !entry.code().equalsIgnoreCase(code.trim())) {
            throw new AppApiException(400, "图形验证码不正确或已过期", "INVALID_CAPTCHA",
                    ResultCode.PARAM_INVALID.getCode());
        }
    }

    private void purgeExpired() {
        long now = System.currentTimeMillis();
        codes.entrySet().removeIf(item -> item.getValue().expiresAt() < now);
    }

    private String generateCode() {
        StringBuilder builder = new StringBuilder(4);
        for (int i = 0; i < 4; i++) {
            builder.append(POOL[random.nextInt(POOL.length)]);
        }
        return builder.toString();
    }

    private String render(String code) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(new Color(0xF5, 0xF8, 0xF8));
            graphics.fillRect(0, 0, WIDTH, HEIGHT);

            // 干扰线
            graphics.setStroke(new BasicStroke(1.2f));
            for (int i = 0; i < 6; i++) {
                graphics.setColor(new Color(120 + random.nextInt(100),
                        120 + random.nextInt(100), 120 + random.nextInt(100)));
                graphics.drawLine(random.nextInt(WIDTH), random.nextInt(HEIGHT),
                        random.nextInt(WIDTH), random.nextInt(HEIGHT));
            }

            // 字符带轻微旋转，降低 OCR 识别率
            graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
            for (int i = 0; i < code.length(); i++) {
                Graphics2D glyph = (Graphics2D) graphics.create();
                int x = 10 + i * 26;
                int y = 30;
                glyph.rotate((random.nextDouble() - 0.5) * 0.5, x, y);
                glyph.setColor(new Color(20 + random.nextInt(80),
                        60 + random.nextInt(80), 70 + random.nextInt(80)));
                glyph.drawString(String.valueOf(code.charAt(i)), x, y);
                glyph.dispose();
            }
        } finally {
            graphics.dispose();
        }

        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", output);
            return Base64.getEncoder().encodeToString(output.toByteArray());
        } catch (IOException e) {
            throw new IllegalStateException("图形验证码生成失败", e);
        }
    }

    private record CaptchaEntry(String code, long expiresAt) {
    }
}
