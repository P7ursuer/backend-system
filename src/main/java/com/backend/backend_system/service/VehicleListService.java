package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.VehicleList;
import com.backend.backend_system.mapper.VehicleListMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VehicleListService {

    private final VehicleListMapper vehicleListMapper;

    public PageResult<VehicleList> page(String plateNo, String listType, PageQuery pageQuery) {
        return PageResult.of(vehicleListMapper.count(plateNo, listType),
                vehicleListMapper.selectPage(plateNo, listType, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public void create(VehicleList list) {
        vehicleListMapper.insert(list);
    }

    public void update(VehicleList list) {
        vehicleListMapper.update(list);
    }

    public void delete(Long id) {
        vehicleListMapper.deleteById(id);
    }
}
