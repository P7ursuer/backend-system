package com.backend.backend_system.service;

import com.backend.backend_system.entity.FeeRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 停车费计算器。
 *
 * 计费口径：
 * 1. 入场后的免费时长不计费，免费时长只扣一次；
 * 2. 免费时长之后的首个「首时段」按首时段价整体收取（跨零点也只收一次）；
 * 3. 首时段之外的时长按「续时段」单价计时，落在夜间时段（nightStart~nightEnd）的
 *    部分使用夜间单价，未配置夜间单价时回落续时段单价；
 * 4. 单日封顶按自然日（0 点切分）分别应用，跨天停车不会只收一天封顶；
 * 5. 金额保留 2 位小数。
 */
@Component
public class FeeCalculator {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("H:mm");

    public BigDecimal calculate(FeeRule rule, LocalDateTime entrance, LocalDateTime exit) {
        if (rule == null || entrance == null || exit == null || !exit.isAfter(entrance)) {
            return BigDecimal.ZERO;
        }
        int freeMinutes = positive(rule.getFreeMinutes());
        LocalDateTime chargeStart = entrance.plusMinutes(freeMinutes);
        if (!exit.isAfter(chargeStart)) {
            return BigDecimal.ZERO;
        }

        int firstPeriodMinutes = positive(rule.getFirstPeriodMinutes());
        LocalDateTime firstPeriodEnd = chargeStart.plusMinutes(firstPeriodMinutes);
        BigDecimal firstPeriodPrice = money(rule.getFirstPeriodPrice());
        int unitMinutes = Math.max(1, positive(rule.getUnitPeriodMinutes()));
        BigDecimal unitPrice = money(rule.getUnitPeriodPrice());
        BigDecimal nightPrice = rule.getNightUnitPrice() == null ? unitPrice : money(rule.getNightUnitPrice());
        BigDecimal dailyCap = rule.getDailyCap();
        LocalTime nightStart = parseTime(rule.getNightStart());
        LocalTime nightEnd = parseTime(rule.getNightEnd());
        boolean nightEnabled = nightStart != null && nightEnd != null && !nightStart.equals(nightEnd);

        List<LocalDateTime> points = boundaries(chargeStart, exit, firstPeriodEnd, nightStart, nightEnd, nightEnabled);

        Map<LocalDate, DayUsage> usageByDay = new LinkedHashMap<>();
        for (int i = 0; i < points.size() - 1; i++) {
            LocalDateTime segmentStart = points.get(i);
            LocalDateTime segmentEnd = points.get(i + 1);
            double minutes = Duration.between(segmentStart, segmentEnd).toSeconds() / 60.0;
            if (minutes <= 0) {
                continue;
            }
            DayUsage usage = usageByDay.computeIfAbsent(segmentStart.toLocalDate(), d -> new DayUsage());
            if (segmentStart.isBefore(firstPeriodEnd)) {
                // 首时段按整体价收取，不参与续时段计价
                continue;
            }
            if (nightEnabled && isNight(segmentStart.toLocalTime(), nightStart, nightEnd)) {
                usage.nightMinutes += minutes;
            } else {
                usage.dayMinutes += minutes;
            }
        }

        LocalDate firstDay = chargeStart.toLocalDate();
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<LocalDate, DayUsage> entry : usageByDay.entrySet()) {
            BigDecimal dayFee = BigDecimal.ZERO;
            if (firstPeriodMinutes > 0 && entry.getKey().equals(firstDay)) {
                dayFee = dayFee.add(firstPeriodPrice);
            }
            dayFee = dayFee.add(unitPrice.multiply(BigDecimal.valueOf(units(entry.getValue().dayMinutes, unitMinutes))));
            dayFee = dayFee.add(nightPrice.multiply(BigDecimal.valueOf(units(entry.getValue().nightMinutes, unitMinutes))));
            if (dailyCap != null && dailyCap.compareTo(BigDecimal.ZERO) > 0 && dayFee.compareTo(dailyCap) > 0) {
                dayFee = dailyCap;
            }
            total = total.add(dayFee);
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    /** 切分点：免费结束点、首时段结束点、自然日 0 点、夜间起止点 */
    private List<LocalDateTime> boundaries(LocalDateTime chargeStart, LocalDateTime exit,
                                           LocalDateTime firstPeriodEnd,
                                           LocalTime nightStart, LocalTime nightEnd, boolean nightEnabled) {
        List<LocalDateTime> points = new ArrayList<>();
        points.add(chargeStart);
        points.add(exit);
        if (firstPeriodEnd.isAfter(chargeStart) && firstPeriodEnd.isBefore(exit)) {
            points.add(firstPeriodEnd);
        }
        LocalDate day = chargeStart.toLocalDate().minusDays(1);
        LocalDate lastDay = exit.toLocalDate();
        while (!day.isAfter(lastDay)) {
            LocalDateTime midnight = day.plusDays(1).atStartOfDay();
            addIfInside(points, midnight, chargeStart, exit);
            if (nightEnabled) {
                addIfInside(points, day.atTime(nightStart), chargeStart, exit);
                addIfInside(points, day.atTime(nightEnd), chargeStart, exit);
            }
            day = day.plusDays(1);
        }
        points.sort(LocalDateTime::compareTo);
        List<LocalDateTime> distinct = new ArrayList<>(points.size());
        for (LocalDateTime point : points) {
            if (distinct.isEmpty() || !distinct.get(distinct.size() - 1).equals(point)) {
                distinct.add(point);
            }
        }
        return distinct;
    }

    private void addIfInside(List<LocalDateTime> points, LocalDateTime point,
                             LocalDateTime from, LocalDateTime to) {
        if (point.isAfter(from) && point.isBefore(to)) {
            points.add(point);
        }
    }

    /** 夜间时段判断，nightStart > nightEnd 视为跨零点 */
    private boolean isNight(LocalTime time, LocalTime nightStart, LocalTime nightEnd) {
        if (nightStart.isBefore(nightEnd)) {
            return !time.isBefore(nightStart) && time.isBefore(nightEnd);
        }
        return !time.isBefore(nightStart) || time.isBefore(nightEnd);
    }

    private long units(double minutes, int unitMinutes) {
        if (minutes <= 0) {
            return 0;
        }
        return (long) Math.ceil(minutes / unitMinutes);
    }

    private LocalTime parseTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalTime.parse(value.trim(), HH_MM);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private int positive(Integer value) {
        return value == null || value < 0 ? 0 : value;
    }

    private BigDecimal money(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private static final class DayUsage {
        private double dayMinutes;
        private double nightMinutes;
    }
}
