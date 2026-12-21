package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.Vehicle;
import com.backend.backend_system.mapper.VehicleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleMapper vehicleMapper;

    public PageResult<Vehicle> page(String plateNo, String vehicleCategory, PageQuery pageQuery) {
        return PageResult.of(vehicleMapper.count(plateNo, vehicleCategory),
                vehicleMapper.selectPage(plateNo, vehicleCategory, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public Vehicle getById(Long id) {
        return vehicleMapper.findById(id);
    }

    public void create(Vehicle vehicle) {
        vehicleMapper.insert(vehicle);
    }

    public void update(Vehicle vehicle) {
        vehicleMapper.update(vehicle);
    }

    public void delete(Long id) {
        vehicleMapper.deleteById(id);
    }
}
