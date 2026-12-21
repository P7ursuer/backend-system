package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.VehicleAccessRecord;
import com.backend.backend_system.mapper.VehicleAccessRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccessRecordService {

    private final VehicleAccessRecordMapper accessRecordMapper;

    public PageResult<VehicleAccessRecord> page(String plateNo, String entranceExit, Long lotId, PageQuery pageQuery) {
        return PageResult.of(accessRecordMapper.count(plateNo, entranceExit, lotId),
                accessRecordMapper.selectPage(plateNo, entranceExit, lotId, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    /**
     * 人工纠错：修正识别错误的车牌
     */
    public void correct(Long id, String plateNo) {
        accessRecordMapper.correct(id, plateNo, plateNo);
    }
}
