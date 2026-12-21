package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class OpenGateRecord extends BaseEntity {

    private Long deviceId;
    private Long lotId;
    private String plateNo;
    private String reason;
    private Long operatorId;
    private String operatorName;
    private String imageUrl;
}
