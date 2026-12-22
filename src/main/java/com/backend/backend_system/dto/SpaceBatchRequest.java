package com.backend.backend_system.dto;

import lombok.Data;

import java.util.List;

/** 车位批量生成请求：按「排前缀 + 每排数量」生成 A01、A02… 形式的车位编号 */
@Data
public class SpaceBatchRequest {

    private Long lotId;
    private Long areaId;
    /** 排前缀，如 A / B / C / D */
    private List<String> rows;
    /** 每排生成数量 */
    private Integer count;
    /** 起始编号，默认 1 */
    private Integer start;
    private String spaceType;
    private String status;
}
