package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class WorkOrder extends BaseEntity {

    private String orderNo;
    private String type;
    private String title;
    private String content;
    private String status;
    private String applicant;
    private String assignee;
}
