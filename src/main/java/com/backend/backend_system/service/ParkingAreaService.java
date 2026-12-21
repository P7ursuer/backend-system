package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.ParkingArea;
import com.backend.backend_system.mapper.ParkingAreaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ParkingAreaService {

    private final ParkingAreaMapper areaMapper;

    public PageResult<ParkingArea> page(Long lotId, String areaName, PageQuery pageQuery) {
        return PageResult.of(areaMapper.count(lotId, areaName),
                areaMapper.selectPage(lotId, areaName, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public List<ParkingArea> listByLot(Long lotId) {
        return areaMapper.selectByLotId(lotId);
    }

    public void create(ParkingArea area) {
        areaMapper.insert(area);
    }

    public void update(ParkingArea area) {
        areaMapper.update(area);
    }

    public void delete(Long id) {
        areaMapper.deleteById(id);
    }
}
