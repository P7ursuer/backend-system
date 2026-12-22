package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.ParkingLot;
import com.backend.backend_system.mapper.ParkingLotMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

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
        normalizeCode(lot);
        lotMapper.insert(lot);
    }

    public void update(ParkingLot lot) {
        normalizeCode(lot);
        lotMapper.update(lot);
    }

    /** 车场编码唯一：空串统一存 NULL，避免空串撞唯一索引；重复编码给出友好提示 */
    private void normalizeCode(ParkingLot lot) {
        if (!StringUtils.hasText(lot.getLotCode())) {
            lot.setLotCode(null);
            return;
        }
        String code = lot.getLotCode().trim();
        ParkingLot existing = lotMapper.findByCode(code);
        if (existing != null && !Objects.equals(existing.getId(), lot.getId())) {
            throw new BusinessException("车场编码「" + code + "」已被其他停车场占用");
        }
        lot.setLotCode(code);
    }

    public void delete(Long id) {
        lotMapper.deleteById(id);
    }
}
