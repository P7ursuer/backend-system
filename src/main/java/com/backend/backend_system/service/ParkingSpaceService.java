package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.ParkingSpace;
import com.backend.backend_system.mapper.ParkingSpaceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ParkingSpaceService {

    private final ParkingSpaceMapper spaceMapper;

    public PageResult<ParkingSpace> page(Long lotId, Long areaId, String spaceNo, String status, PageQuery pageQuery) {
        return PageResult.of(spaceMapper.count(lotId, areaId, spaceNo, status),
                spaceMapper.selectPage(lotId, areaId, spaceNo, status, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public ParkingSpace getById(Long id) {
        return spaceMapper.findById(id);
    }

    public void create(ParkingSpace space) {
        spaceMapper.insert(space);
    }

    public void update(ParkingSpace space) {
        spaceMapper.update(space);
    }

    public void delete(Long id) {
        spaceMapper.deleteById(id);
    }

    public void updateStatus(Long id, String status) {
        ParkingSpace space = spaceMapper.findById(id);
        if (space == null) {
            throw new BusinessException("车位不存在");
        }
        // 手动改状态（维修/预留等）时清空占用车牌
        String occupiedPlate = "OCCUPIED".equals(status) ? space.getOccupiedPlate() : null;
        spaceMapper.updateStatus(id, status, occupiedPlate);
    }

    /**
     * 车位资源统计：按停车场/区域统计总位、余位、占用、故障等
     */
    public Map<String, Object> stats(Long lotId) {
        Map<String, Object> result = new HashMap<>();
        result.put("total", spaceMapper.countByLot(lotId));
        result.put("free", spaceMapper.countFreeByLot(lotId));
        List<Map<String, Object>> byStatus = spaceMapper.countGroupByStatus(lotId);
        long occupied = 0;
        long fault = 0;
        long reserved = 0;
        for (Map<String, Object> row : byStatus) {
            String status = String.valueOf(row.get("status"));
            long cnt = ((Number) row.get("cnt")).longValue();
            switch (status) {
                case "OCCUPIED" -> occupied = cnt;
                case "FAULT" -> fault = cnt;
                case "RESERVED" -> reserved = cnt;
                default -> { }
            }
        }
        result.put("occupied", occupied);
        result.put("fault", fault);
        result.put("reserved", reserved);
        result.put("byArea", spaceMapper.statByArea(lotId));
        return result;
    }
}
