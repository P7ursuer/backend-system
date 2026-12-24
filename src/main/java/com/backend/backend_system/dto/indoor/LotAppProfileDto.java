package com.backend.backend_system.dto.indoor;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 车场面向 App 的展示配置
 */
@Data
public class LotAppProfileDto {

    private Long lotId;
    private String priceDescription;
    private List<String> tags = new ArrayList<>();
    private String entranceName;
    private Integer geoFenceMeters;
    private String entryFloorId;
    private Integer navEnabled;
}
