package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class DeviceAlarm extends BaseEntity {

    private Long deviceId;
    private String alarmType;
    private String alarmContent;
    private String status;
    private String processBy;
    private LocalDateTime processTime;
    private String processResult;
}
