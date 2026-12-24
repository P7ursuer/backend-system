package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class ParkingArea extends BaseEntity {

    private Long lotId;
    private String areaName;
    private String areaCode;
    private String floorNo;
    private String imageUrl;
    private String mapUrl;
    /** 平面图像素尺寸与比例尺（1 像素对应米数） */
    private Integer planWidthPx;
    private Integer planHeightPx;
    private BigDecimal metersPerPx;
    private String entryNodeCode;
    private String exitNodeCode;
    /** DRAFT 草稿 / PUBLISHED 已发布 */
    private String navStatus;
    private Long rev;
    private Integer deleted;
    private Integer sort;
    private String remark;
}
