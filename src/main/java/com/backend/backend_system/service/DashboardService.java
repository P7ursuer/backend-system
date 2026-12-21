package com.backend.backend_system.service;

import com.backend.backend_system.mapper.DeviceMapper;
import com.backend.backend_system.mapper.ParkingOrderMapper;
import com.backend.backend_system.mapper.ParkingSpaceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ParkingSpaceMapper spaceMapper;
    private final DeviceMapper deviceMapper;
    private final ParkingOrderMapper orderMapper;

    /**
     * 运营总览看板
     */
    public Map<String, Object> overview() {
        Map<String, Object> result = new HashMap<>();
        long totalSpaces = spaceMapper.countAll();
        long freeSpaces = spaceMapper.countAllFree();
        long occupied = spaceMapper.countAllOccupied();
        long totalDevices = deviceMapper.countAll();
        long onlineDevices = deviceMapper.countOnline();

        result.put("totalSpaces", totalSpaces);
        result.put("freeSpaces", freeSpaces);
        result.put("occupiedSpaces", occupied);
        result.put("todayOrders", orderMapper.countTodayOrders());
        result.put("todayIncome", orderMapper.sumTodayIncome());
        result.put("unpaidOrders", orderMapper.countUnpaid());
        result.put("totalDevices", totalDevices);
        result.put("onlineDevices", onlineDevices);
        result.put("deviceOnlineRate", totalDevices == 0 ? 0 : (double) onlineDevices / totalDevices);
        return result;
    }

    /**
     * 收入分析（近 N 天趋势）
     */
    public Map<String, Object> income(int days) {
        int n = Math.max(1, days);
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(n - 1L);

        List<Map<String, Object>> trend = orderMapper.incomeTrend(start.toString(), end.toString());
        BigDecimal total = BigDecimal.ZERO;
        for (Map<String, Object> row : trend) {
            Object amount = row.get("amount");
            if (amount != null) {
                total = total.add(new BigDecimal(amount.toString()));
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("days", n);
        result.put("total", total);
        result.put("trend", trend);
        return result;
    }
}
