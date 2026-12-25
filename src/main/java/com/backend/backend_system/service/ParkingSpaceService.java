package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.dto.SpaceBatchRequest;
import com.backend.backend_system.entity.ParkingSpace;
import com.backend.backend_system.mapper.ParkingSpaceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ParkingSpaceService {

    private final ParkingSpaceMapper spaceMapper;
    private final SyncRevService syncRevService;
    private final DataScopeService dataScopeService;

    public PageResult<ParkingSpace> page(Long lotId, Long areaId, String spaceNo, String status, PageQuery pageQuery) {
        List<Long> lotIds = dataScopeService.lotIds();
        return PageResult.of(spaceMapper.count(lotId, lotIds, areaId, spaceNo, status),
                spaceMapper.selectPage(lotId, lotIds, areaId, spaceNo, status,
                        pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public ParkingSpace getById(Long id) {
        return spaceMapper.findById(id);
    }

    @Transactional
    public void create(ParkingSpace space) {
        prepareGeometry(space);
        space.setDeleted(0);
        space.setRev(syncRevService.nextRev());
        if (!StringUtils.hasText(space.getStatus())) {
            space.setStatus("FREE");
        }
        try {
            spaceMapper.insert(space);
        } catch (DuplicateKeyException e) {
            // 同编号车位曾被软删：走恢复分支，保持唯一键约束不被破坏
            ParkingSpace deleted = space.getAreaId() == null ? null
                    : spaceMapper.selectDeletedByAreaAndNo(space.getAreaId(), space.getSpaceNo());
            if (deleted == null) {
                throw e;
            }
            space.setId(deleted.getId());
            spaceMapper.restore(space);
        }
    }

    private void prepareGeometry(ParkingSpace space) {
        if (space.getWidth() == null) {
            space.setWidth(new BigDecimal("4.60"));
        }
        if (space.getHeight() == null) {
            space.setHeight(new BigDecimal("7.00"));
        }
        if (space.getNearElevator() == null) {
            space.setNearElevator(0);
        }
    }

    /**
     * 按「排前缀 + 每排数量」批量生成车位，编号自动补两位（A01…），已存在的编号自动跳过
     *
     * @return 实际新增的车位数
     */
    public int batchCreate(SpaceBatchRequest request) {
        if (request.getLotId() == null || request.getAreaId() == null) {
            throw new BusinessException("请选择停车场和区域");
        }
        List<String> rows = request.getRows() == null ? List.of() : request.getRows().stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .toList();
        if (rows.isEmpty()) {
            throw new BusinessException("请至少选择一个车位排前缀");
        }
        int start = request.getStart() == null || request.getStart() < 1 ? 1 : request.getStart();
        int count = request.getCount() == null ? 0 : request.getCount();
        if (count < 1) {
            throw new BusinessException("每排数量至少为 1");
        }
        if (rows.size() * count > 500) {
            throw new BusinessException("一次最多生成 500 个车位，请分批操作");
        }

        Set<String> existing = new HashSet<>(spaceMapper.selectNosByArea(request.getAreaId()));
        long rev = syncRevService.nextRev();
        int inserted = 0;
        for (String row : rows) {
            for (int i = start; i < start + count; i++) {
                String spaceNo = row + String.format("%02d", i);
                if (!existing.add(spaceNo)) {
                    continue;
                }
                ParkingSpace space = new ParkingSpace();
                space.setLotId(request.getLotId());
                space.setAreaId(request.getAreaId());
                space.setSpaceNo(spaceNo);
                space.setSpaceType(StringUtils.hasText(request.getSpaceType()) ? request.getSpaceType() : "STANDARD");
                space.setStatus(StringUtils.hasText(request.getStatus()) ? request.getStatus() : "FREE");
                prepareGeometry(space);
                space.setDeleted(0);
                space.setRev(rev);
                ParkingSpace deleted = spaceMapper.selectDeletedByAreaAndNo(request.getAreaId(), spaceNo);
                if (deleted != null) {
                    space.setId(deleted.getId());
                    spaceMapper.restore(space);
                } else {
                    spaceMapper.insert(space);
                }
                inserted++;
            }
        }
        return inserted;
    }

    @Transactional
    public void update(ParkingSpace space) {
        space.setRev(syncRevService.nextRev());
        spaceMapper.update(space);
    }

    @Transactional
    public void delete(Long id) {
        ParkingSpace space = spaceMapper.findById(id);
        if (space == null) {
            throw new BusinessException("车位不存在或已删除");
        }
        spaceMapper.softDelete(id, syncRevService.nextRev());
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
