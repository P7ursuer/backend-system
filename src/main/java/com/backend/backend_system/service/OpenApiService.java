package com.backend.backend_system.service;

import com.backend.backend_system.dto.PaymentCallbackRequest;
import com.backend.backend_system.entity.VehicleAccessRecord;
import com.backend.backend_system.mapper.DeviceMapper;
import com.backend.backend_system.mapper.ParkingSpaceMapper;
import com.backend.backend_system.mapper.VehicleAccessRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 开放接口服务：供场端设备、前端小程序/APP、第三方系统调用
 */
@Service
@RequiredArgsConstructor
public class OpenApiService {

    private final DeviceMapper deviceMapper;
    private final VehicleAccessRecordMapper accessRecordMapper;
    private final ParkingSpaceMapper spaceMapper;
    private final NavigationService navigationService;
    private final PaymentService paymentService;

    public void deviceHeartbeat(Long deviceId, String status) {
        deviceMapper.heartbeat(deviceId, status, LocalDateTime.now());
    }

    public void reportAccess(VehicleAccessRecord record) {
        if (record.getPassTime() == null) {
            record.setPassTime(LocalDateTime.now());
        }
        accessRecordMapper.insert(record);
    }

    public void reportSpaceStatus(Long spaceId, String status, String occupiedPlate) {
        spaceMapper.updateStatus(spaceId, status, occupiedPlate);
    }

    public Map<String, Object> available(Long lotId) {
        return navigationService.available(lotId);
    }

    public void paymentCallback(PaymentCallbackRequest request) {
        paymentService.callback(request);
    }
}
