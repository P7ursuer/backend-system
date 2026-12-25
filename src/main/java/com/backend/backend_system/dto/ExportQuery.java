package com.backend.backend_system.dto;

import lombok.Data;

/**
 * 导出筛选条件：与各列表页查询参数保持一致。
 */
@Data
public class ExportQuery {

    private String plateNo;
    private String payStatus;
    private String status;
    private String channel;
    private String orderNo;
    private String entranceExit;
    private String vehicleCategory;
    private String phone;
    private String username;
    private Long lotId;
}
