package com.backend.backend_system.dto.indoor;

import lombok.Data;

/**
 * 路网批量导入：可直接提交 JSON 图，也可提交 CSV 文本（[NODES]/[EDGES]/[LANDMARKS] 分段）
 */
@Data
public class IndoorGraphImportRequest {

    private IndoorGraphDto graph;
    private String csv;
}
