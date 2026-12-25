package com.backend.backend_system.service;

import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.entity.ParkingArea;
import com.backend.backend_system.entity.ParkingLot;
import com.backend.backend_system.entity.ParkingSpace;
import com.backend.backend_system.mapper.DeviceMapper;
import com.backend.backend_system.mapper.ParkingAreaMapper;
import com.backend.backend_system.mapper.ParkingLotMapper;
import com.backend.backend_system.mapper.ParkingOrderMapper;
import com.backend.backend_system.mapper.ParkingSpaceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ParkingSpaceMapper spaceMapper;
    private final DeviceMapper deviceMapper;
    private final ParkingOrderMapper orderMapper;
    private final ParkingLotMapper lotMapper;
    private final ParkingAreaMapper areaMapper;
    private final DataScopeService dataScopeService;

    /**
     * 运营总览看板
     */
    public Map<String, Object> overview() {
        List<Long> lotIds = dataScopeService.lotIds();
        Map<String, Object> result = new HashMap<>();
        long totalSpaces = spaceMapper.countAll(lotIds);
        long freeSpaces = spaceMapper.countAllFree(lotIds);
        long occupied = spaceMapper.countAllOccupied(lotIds);
        long totalDevices = deviceMapper.countAll(lotIds);
        long onlineDevices = deviceMapper.countOnline(lotIds);

        result.put("totalSpaces", totalSpaces);
        result.put("freeSpaces", freeSpaces);
        result.put("occupiedSpaces", occupied);
        result.put("todayOrders", orderMapper.countTodayOrders(lotIds));
        result.put("todayIncome", orderMapper.sumTodayIncome(lotIds));
        result.put("unpaidOrders", orderMapper.countUnpaid(lotIds));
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

        List<Map<String, Object>> trend = orderMapper.incomeTrend(start.toString(), end.toString(),
                dataScopeService.lotIds());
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

    /**
     * 大屏实时快照：单个停车场的车位总量、状态分布、区域分布与车位明细
     * 计数数组下标：0 总数 / 1 空闲 / 2 占用 / 3 预留 / 4 故障
     */
    public Map<String, Object> screen(Long lotId) {
        ParkingLot lot = lotId == null ? null : lotMapper.findById(lotId);
        if (lot == null) {
            throw new BusinessException("停车场不存在");
        }
        List<Long> scope = dataScopeService.lotIds();
        if (scope != null && !scope.contains(lotId)) {
            throw new BusinessException("无权查看该停车场数据");
        }
        List<ParkingSpace> spaces = spaceMapper.selectByLotId(lotId);
        List<ParkingArea> areas = areaMapper.selectByLotId(lotId);

        int[] lotCounts = new int[5];
        Map<Long, int[]> areaCounts = new LinkedHashMap<>();
        areas.forEach(area -> areaCounts.put(area.getId(), new int[5]));

        List<Map<String, Object>> spaceViews = new ArrayList<>(spaces.size());
        for (ParkingSpace space : spaces) {
            String status = space.getStatus() == null ? "FREE" : space.getStatus();
            int index = statusIndex(status);
            lotCounts[0]++;
            lotCounts[index]++;
            int[] counts = areaCounts.get(space.getAreaId());
            if (counts != null) {
                counts[0]++;
                counts[index]++;
            }
            Map<String, Object> view = new LinkedHashMap<>();
            view.put("id", space.getId());
            view.put("areaId", space.getAreaId());
            view.put("spaceNo", space.getSpaceNo());
            view.put("status", status);
            view.put("occupiedPlate", space.getOccupiedPlate());
            spaceViews.add(view);
        }

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", lotCounts[0]);
        stats.put("free", lotCounts[1]);
        stats.put("occupied", lotCounts[2]);
        stats.put("reserved", lotCounts[3]);
        stats.put("fault", lotCounts[4]);
        stats.put("occupancyRate", rate(lotCounts[2], lotCounts[0]));

        List<Map<String, Object>> areaStats = new ArrayList<>(areas.size());
        for (ParkingArea area : areas) {
            int[] counts = areaCounts.get(area.getId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("areaId", area.getId());
            row.put("areaName", area.getAreaName());
            row.put("floorNo", area.getFloorNo());
            row.put("total", counts[0]);
            row.put("free", counts[1]);
            row.put("occupied", counts[2]);
            row.put("reserved", counts[3]);
            row.put("fault", counts[4]);
            row.put("occupancyRate", rate(counts[2], counts[0]));
            areaStats.add(row);
        }

        Map<String, Object> lotView = new LinkedHashMap<>();
        lotView.put("id", lot.getId());
        lotView.put("lotCode", lot.getLotCode());
        lotView.put("lotName", lot.getLotName());
        lotView.put("address", lot.getAddress());
        lotView.put("businessHours", lot.getBusinessHours());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("lot", lotView);
        result.put("stats", stats);
        result.put("areas", areaStats);
        result.put("spaces", spaceViews);
        result.put("updatedAt", LocalDateTime.now());
        return result;
    }

    private int statusIndex(String status) {
        return switch (status) {
            case "OCCUPIED" -> 2;
            case "RESERVED" -> 3;
            case "FAULT" -> 4;
            default -> 1;
        };
    }

    private double rate(int used, int total) {
        return total == 0 ? 0D : (double) used / total;
    }
}
