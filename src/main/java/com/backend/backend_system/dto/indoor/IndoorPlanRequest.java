package com.backend.backend_system.dto.indoor;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 楼层平面图与比例尺标定参数
 */
@Data
public class IndoorPlanRequest {

    private String imageUrl;
    private Integer planWidthPx;
    private Integer planHeightPx;
    private BigDecimal metersPerPx;
    private String entryNodeCode;
    private String exitNodeCode;
}
