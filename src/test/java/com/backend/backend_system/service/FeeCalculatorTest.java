package com.backend.backend_system.service;

import com.backend.backend_system.entity.FeeRule;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 计费口径验证：免费时长、首时段、续时段、夜间价与按日封顶。
 */
class FeeCalculatorTest {

    private final FeeCalculator calculator = new FeeCalculator();

    /** 与 data.sql 中示例规则一致：免费 30 分钟、首 60 分钟 5 元、每 30 分钟 2 元、单日封顶 30 元、夜间 22:00-08:00 每 30 分钟 1 元 */
    private FeeRule standardRule() {
        FeeRule rule = new FeeRule();
        rule.setFreeMinutes(30);
        rule.setFirstPeriodMinutes(60);
        rule.setFirstPeriodPrice(new BigDecimal("5.00"));
        rule.setUnitPeriodMinutes(30);
        rule.setUnitPeriodPrice(new BigDecimal("2.00"));
        rule.setDailyCap(new BigDecimal("30.00"));
        rule.setNightStart("22:00");
        rule.setNightEnd("08:00");
        rule.setNightUnitPrice(new BigDecimal("1.00"));
        return rule;
    }

    private void assertFee(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "期望 " + expected + "，实际 " + actual);
    }

    @Test
    void 免费时长内不收费() {
        BigDecimal fee = calculator.calculate(standardRule(),
                LocalDateTime.of(2026, 1, 1, 10, 0),
                LocalDateTime.of(2026, 1, 1, 10, 20));
        assertFee("0", fee);
    }

    @Test
    void 超出免费时长收取首时段价() {
        BigDecimal fee = calculator.calculate(standardRule(),
                LocalDateTime.of(2026, 1, 1, 10, 0),
                LocalDateTime.of(2026, 1, 1, 10, 45));
        assertFee("5.00", fee);
    }

    @Test
    void 首时段之后按续时段计价() {
        // 停 2 小时：免费 30 + 首时段 60（5 元）+ 续 30 分钟（1 个续时段 2 元）
        BigDecimal fee = calculator.calculate(standardRule(),
                LocalDateTime.of(2026, 1, 1, 10, 0),
                LocalDateTime.of(2026, 1, 1, 12, 0));
        assertFee("7.00", fee);
    }

    @Test
    void 跨天停车按自然日分别封顶() {
        // 2026-01-01 12:00 → 2026-01-03 12:00，跨 3 个自然日，每天都被封顶到 30 元
        BigDecimal fee = calculator.calculate(standardRule(),
                LocalDateTime.of(2026, 1, 1, 12, 0),
                LocalDateTime.of(2026, 1, 3, 12, 0));
        assertFee("90.00", fee);
    }

    @Test
    void 夜间时段使用夜间单价() {
        FeeRule rule = standardRule();
        rule.setFreeMinutes(0);
        rule.setFirstPeriodMinutes(0);
        rule.setDailyCap(null);
        // 21:00-23:00：21-22 点按 2 元/30 分钟（4 元），22-23 点按夜间 1 元/30 分钟（2 元）
        BigDecimal fee = calculator.calculate(rule,
                LocalDateTime.of(2026, 1, 1, 21, 0),
                LocalDateTime.of(2026, 1, 1, 23, 0));
        assertFee("6.00", fee);
    }

    @Test
    void 未配置夜间单价时回落到续时段单价() {
        FeeRule rule = standardRule();
        rule.setFreeMinutes(0);
        rule.setFirstPeriodMinutes(0);
        rule.setDailyCap(null);
        rule.setNightUnitPrice(null);
        BigDecimal fee = calculator.calculate(rule,
                LocalDateTime.of(2026, 1, 1, 21, 0),
                LocalDateTime.of(2026, 1, 1, 23, 0));
        assertFee("8.00", fee);
    }

    @Test
    void 首时段跨零点只收一次首时段价() {
        FeeRule rule = standardRule();
        rule.setFreeMinutes(0);
        rule.setFirstPeriodMinutes(120);
        rule.setDailyCap(null);
        BigDecimal fee = calculator.calculate(rule,
                LocalDateTime.of(2026, 1, 1, 23, 0),
                LocalDateTime.of(2026, 1, 2, 1, 0));
        assertFee("5.00", fee);
    }
}
