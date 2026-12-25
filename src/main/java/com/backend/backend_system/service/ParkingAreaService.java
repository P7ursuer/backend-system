package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.ParkingArea;
import com.backend.backend_system.mapper.ParkingAreaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ParkingAreaService {

    private final ParkingAreaMapper areaMapper;
    private final SyncRevService syncRevService;
    private final DataScopeService dataScopeService;

    public PageResult<ParkingArea> page(Long lotId, String areaName, PageQuery pageQuery) {
        List<Long> lotIds = dataScopeService.lotIds();
        return PageResult.of(areaMapper.count(lotId, lotIds, areaName),
                areaMapper.selectPage(lotId, lotIds, areaName, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public List<ParkingArea> listByLot(Long lotId) {
        return areaMapper.selectByLotId(lotId);
    }

    @Transactional
    public void create(ParkingArea area) {
        area.setDeleted(0);
        area.setRev(syncRevService.nextRev());
        area.setNavStatus("DRAFT");
        areaMapper.insert(area);
    }

    @Transactional
    public void update(ParkingArea area) {
        ParkingArea current = areaMapper.findById(area.getId());
        if (current == null) {
            throw new BusinessException("楼层不存在或已删除");
        }
        // 平面图与导航配置由「平面图」入口单独维护，楼层档案编辑不覆盖
        if (area.getImageUrl() == null) {
            area.setImageUrl(current.getImageUrl());
        }
        if (area.getMapUrl() == null) {
            area.setMapUrl(current.getMapUrl());
        }
        if (area.getPlanWidthPx() == null) {
            area.setPlanWidthPx(current.getPlanWidthPx());
        }
        if (area.getPlanHeightPx() == null) {
            area.setPlanHeightPx(current.getPlanHeightPx());
        }
        if (area.getMetersPerPx() == null) {
            area.setMetersPerPx(current.getMetersPerPx());
        }
        if (area.getEntryNodeCode() == null) {
            area.setEntryNodeCode(current.getEntryNodeCode());
        }
        if (area.getExitNodeCode() == null) {
            area.setExitNodeCode(current.getExitNodeCode());
        }
        if (area.getNavStatus() == null) {
            area.setNavStatus(current.getNavStatus() == null ? "DRAFT" : current.getNavStatus());
        }
        area.setRev(syncRevService.nextRev());
        areaMapper.update(area);
    }

    @Transactional
    public void delete(Long id) {
        ParkingArea area = areaMapper.findById(id);
        if (area == null) {
            throw new BusinessException("楼层不存在或已删除");
        }
        areaMapper.softDelete(id, syncRevService.nextRev());
    }
}
