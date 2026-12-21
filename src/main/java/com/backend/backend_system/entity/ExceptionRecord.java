package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class ExceptionRecord extends BaseEntity {

    private Long lotId;
    private String plateNo;
    private String exceptionType;
    private String description;
    private String handleType;
    private String handleStatus;
    private String handleBy;
    private LocalDateTime handleTime;
    private String orderNo;
}
