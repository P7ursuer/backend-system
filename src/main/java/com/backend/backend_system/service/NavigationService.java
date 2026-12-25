package com.backend.backend_system.service;

import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.entity.ParkingArea;
import com.backend.backend_system.entity.ParkingLot;
import com.backend.backend_system.entity.ParkingSpace;
import com.backend.backend_system.mapper.ParkingAreaMapper;
import com.backend.backend_system.mapper.ParkingLotMapper;
import com.backend.backend_system.mapper.ParkingSpaceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NavigationService {

    private final ParkingSpaceMapper spaceMapper;
    private final ParkingLotMapper lotMapper;
    private final ParkingAreaMapper areaMapper;

    /**
     * 实时余位数据（单停车场）
     */
    public Map<String, Object> available(Long lotId) {
        Map<String, Object> result = new HashMap<>();
        result.put("lotId", lotId);
        result.put("total", spaceMapper.countByLot(lotId));
        result.put("free", spaceMapper.countFreeByLot(lotId));
        result.put("byArea", spaceMapper.statByArea(lotId));
        return result;
    }

    /**
     * 全部停车场余位总览（供诱导屏/前端导航）
     */
    public List<Map<String, Object>> allLotsAvailable() {
        List<ParkingLot> lots = lotMapper.selectAll(null);
        return lots.stream().map(lot -> {
            Map<String, Object> item = new HashMap<>();
            item.put("lotId", lot.getId());
            item.put("lotName", lot.getLotName());
            item.put("total", lot.getTotalSpaces());
            item.put("free", spaceMapper.countFreeByLot(lot.getId()));
            return item;
        }).toList();
    }

    /**
     * 反向寻车：根据车牌返回停放位置与坐标
     */
    public Map<String, Object> reverseFind(String plateNo) {
        ParkingSpace space = spaceMapper.selectByOccupiedPlate(plateNo);
        if (space == null) {
            throw new BusinessException("未找到该车辆的停放位置");
        }
        Map<String, Object> result = new HashMap<>();
        ParkingLot lot = lotMapper.findById(space.getLotId());
        ParkingArea area = space.getAreaId() == null ? null : areaMapper.findById(space.getAreaId());
        result.put("plateNo", plateNo);
        result.put("lotId", space.getLotId());
        result.put("lotName", lot == null ? null : lot.getLotName());
        result.put("areaId", space.getAreaId());
        result.put("areaName", area == null ? null : area.getAreaName());
        result.put("floorNo", area == null ? null : area.getFloorNo());
        result.put("spaceNo", space.getSpaceNo());
        result.put("x", space.getXCoordinate());
        result.put("y", space.getYCoordinate());
        return result;
    }

    /**
     * 推荐空闲车位（可按车型可停约束过滤）
     */
    public List<ParkingSpace> recommend(Long lotId, String spaceType) {
        List<ParkingSpace> freeSpaces = spaceMapper.selectFreeSpaces(lotId, 100);
        if (spaceType != null && !spaceType.isBlank()) {
            return freeSpaces.stream().filter(s -> spaceType.equals(s.getSpaceType())).toList();
        }
        return freeSpaces;
    }
}
