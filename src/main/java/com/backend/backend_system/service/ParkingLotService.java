package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.dto.indoor.LotAppProfileDto;
import com.backend.backend_system.entity.ParkingLot;
import com.backend.backend_system.mapper.ParkingLotMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ParkingLotService {

    private final ParkingLotMapper lotMapper;
    private final SyncRevService syncRevService;
    private final DataScopeService dataScopeService;

    public PageResult<ParkingLot> page(String lotName, Integer status, PageQuery pageQuery) {
        List<Long> lotIds = dataScopeService.lotIds();
        return PageResult.of(lotMapper.count(lotName, status, lotIds),
                lotMapper.selectPage(lotName, status, lotIds, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public List<ParkingLot> listAll() {
        return lotMapper.selectAll(dataScopeService.lotIds());
    }

    public ParkingLot getById(Long id) {
        return lotMapper.findById(id);
    }

    @Transactional
    public void create(ParkingLot lot) {
        normalizeCode(lot);
        lot.setDeleted(0);
        lot.setRev(syncRevService.nextRev());
        if (lot.getGeoFenceMeters() == null) {
            lot.setGeoFenceMeters(50);
        }
        if (lot.getNavEnabled() == null) {
            lot.setNavEnabled(0);
        }
        lotMapper.insert(lot);
    }

    @Transactional
    public void update(ParkingLot lot) {
        normalizeCode(lot);
        ParkingLot current = lotMapper.findById(lot.getId());
        if (current == null) {
            throw new BusinessException("停车场不存在");
        }
        // App 展示配置只由「App 配置」维护，档案编辑不覆盖
        if (lot.getPriceDescription() == null) {
            lot.setPriceDescription(current.getPriceDescription());
        }
        if (lot.getTags() == null) {
            lot.setTags(current.getTags());
        }
        if (lot.getEntranceName() == null) {
            lot.setEntranceName(current.getEntranceName());
        }
        if (lot.getEntryFloorId() == null) {
            lot.setEntryFloorId(current.getEntryFloorId());
        }
        if (lot.getGeoFenceMeters() == null) {
            lot.setGeoFenceMeters(current.getGeoFenceMeters() == null ? 50 : current.getGeoFenceMeters());
        }
        if (lot.getNavEnabled() == null) {
            lot.setNavEnabled(current.getNavEnabled() == null ? 0 : current.getNavEnabled());
        }
        lot.setRev(syncRevService.nextRev());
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

    @Transactional
    public void delete(Long id) {
        ParkingLot lot = lotMapper.findById(id);
        if (lot == null) {
            throw new BusinessException("停车场不存在");
        }
        lotMapper.softDelete(id, syncRevService.nextRev());
    }

    // ---------------------------------------------------------------- App 展示配置

    public LotAppProfileDto getAppProfile(Long id) {
        ParkingLot lot = lotMapper.findById(id);
        if (lot == null) {
            throw new BusinessException("停车场不存在");
        }
        LotAppProfileDto dto = new LotAppProfileDto();
        dto.setLotId(lot.getId());
        dto.setPriceDescription(lot.getPriceDescription());
        dto.setTags(splitTags(lot.getTags()));
        dto.setEntranceName(lot.getEntranceName());
        dto.setGeoFenceMeters(lot.getGeoFenceMeters());
        dto.setEntryFloorId(lot.getEntryFloorId());
        dto.setNavEnabled(lot.getNavEnabled());
        return dto;
    }

    @Transactional
    public LotAppProfileDto saveAppProfile(Long id, LotAppProfileDto dto) {
        ParkingLot lot = lotMapper.findById(id);
        if (lot == null) {
            throw new BusinessException("停车场不存在");
        }
        lot.setPriceDescription(trimToNull(dto.getPriceDescription()));
        lot.setTags(dto.getTags() == null ? null : String.join("|",
                dto.getTags().stream().map(String::trim).filter(StringUtils::hasText).toList()));
        lot.setEntranceName(trimToNull(dto.getEntranceName()));
        lot.setGeoFenceMeters(dto.getGeoFenceMeters() == null ? 50 : dto.getGeoFenceMeters());
        lot.setEntryFloorId(trimToNull(dto.getEntryFloorId()));
        lot.setNavEnabled(dto.getNavEnabled() == null ? 0 : dto.getNavEnabled());
        lot.setRev(syncRevService.nextRev());
        lotMapper.updateAppProfile(lot);
        return getAppProfile(id);
    }

    private List<String> splitTags(String tags) {
        if (!StringUtils.hasText(tags)) {
            return List.of();
        }
        return Arrays.stream(tags.split("\\|")).map(String::trim).filter(StringUtils::hasText).toList();
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
