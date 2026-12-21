package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class Device extends BaseEntity {

    private Long lotId;
    private String deviceType;
    private String deviceName;
    private String deviceNo;
    private String entranceExit;
    private String ip;
    private String protocol;
    private Long bindSpaceId;
    private String status;
    private LocalDateTime lastHeartbeatTime;
    private String remark;
}
