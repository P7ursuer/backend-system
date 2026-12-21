package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.ParkingLot;
import com.backend.backend_system.mapper.ParkingLotMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ParkingLotService {

    private final ParkingLotMapper lotMapper;

    public PageResult<ParkingLot> page(String lotName, Integer status, PageQuery pageQuery) {
        return PageResult.of(lotMapper.count(lotName, status),
                lotMapper.selectPage(lotName, status, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public List<ParkingLot> listAll() {
        return lotMapper.selectAll();
    }

    public ParkingLot getById(Long id) {
        return lotMapper.findById(id);
    }

    public void create(ParkingLot lot) {
        lotMapper.insert(lot);
    }

    public void update(ParkingLot lot) {
        lotMapper.update(lot);
    }

    public void delete(Long id) {
        lotMapper.deleteById(id);
    }
}
