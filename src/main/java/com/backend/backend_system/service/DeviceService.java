package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.Device;
import com.backend.backend_system.entity.DeviceAlarm;
import com.backend.backend_system.entity.OpenGateRecord;
import com.backend.backend_system.mapper.DeviceAlarmMapper;
import com.backend.backend_system.mapper.DeviceMapper;
import com.backend.backend_system.mapper.OpenGateRecordMapper;
import com.backend.backend_system.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceMapper deviceMapper;
    private final DeviceAlarmMapper alarmMapper;
    private final OpenGateRecordMapper openGateRecordMapper;
    private final DataScopeService dataScopeService;

    public PageResult<Device> page(Long lotId, String deviceType, String deviceName, String status, PageQuery pageQuery) {
        java.util.List<Long> lotIds = dataScopeService.lotIds();
        return PageResult.of(deviceMapper.count(lotId, lotIds, deviceType, deviceName, status),
                deviceMapper.selectPage(lotId, lotIds, deviceType, deviceName, status,
                        pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public Device getById(Long id) {
        return deviceMapper.findById(id);
    }

    public void create(Device device) {
        deviceMapper.insert(device);
    }

    public void update(Device device) {
        deviceMapper.update(device);
    }

    public void delete(Long id) {
        deviceMapper.deleteById(id);
    }

    public void heartbeat(Long id, String status) {
        deviceMapper.heartbeat(id, status, LocalDateTime.now());
    }

    public void updateStatus(Long id, String status) {
        deviceMapper.updateStatus(id, status);
    }

    /**
     * 远程开闸/人工放行，记录操作日志
     */
    @Transactional
    public void openGate(Long deviceId, String plateNo, String reason, String imageUrl) {
        Device device = deviceMapper.findById(deviceId);
        if (device == null) {
            throw new BusinessException("设备不存在");
        }
        if (!"GATE".equals(device.getDeviceType())) {
            throw new BusinessException("该设备不是道闸，无法开闸");
        }
        OpenGateRecord record = new OpenGateRecord();
        record.setDeviceId(deviceId);
        record.setLotId(device.getLotId());
        record.setPlateNo(plateNo);
        record.setReason(reason);
        record.setImageUrl(imageUrl);
        record.setOperatorId(SecurityUtils.getUserId());
        record.setOperatorName(SecurityUtils.getRealName());
        openGateRecordMapper.insert(record);
    }

    public PageResult<OpenGateRecord> gateRecords(String plateNo, PageQuery pageQuery) {
        return PageResult.of(openGateRecordMapper.count(plateNo),
                openGateRecordMapper.selectPage(plateNo, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    // ---- 告警 ----
    public PageResult<DeviceAlarm> alarmPage(Long deviceId, String status, PageQuery pageQuery) {
        return PageResult.of(alarmMapper.count(deviceId, status),
                alarmMapper.selectPage(deviceId, status, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public void alarmCreate(DeviceAlarm alarm) {
        alarmMapper.insert(alarm);
    }

    public void alarmProcess(Long id, String processResult) {
        alarmMapper.process(id, SecurityUtils.getUsername(), processResult);
    }
}
