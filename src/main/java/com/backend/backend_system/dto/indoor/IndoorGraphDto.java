package com.backend.backend_system.dto.indoor;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 楼层路网：管理端编辑器的读写载荷（节点 / 有向边 / 设施 / 车位几何）
 */
@Data
public class IndoorGraphDto {

    private Long areaId;
    private List<Node> nodes = new ArrayList<>();
    private List<Edge> edges = new ArrayList<>();
    private List<Landmark> landmarks = new ArrayList<>();
    /** 只读回显：该楼层全部车位几何，保存时忽略 */
    private List<Spot> spots = new ArrayList<>();

    @Data
    public static class Node {
        private String nodeCode;
        private String nodeType;
        private BigDecimal x;
        private BigDecimal y;
        private Long spaceId;
        /** 也可用车位编号绑定，服务端反查 spaceId */
        private String spaceNo;
        private String label;
    }

    @Data
    public static class Edge {
        private String from;
        private String to;
        private BigDecimal distanceM;
    }

    @Data
    public static class Landmark {
        private String type;
        private BigDecimal x;
        private BigDecimal y;
        private BigDecimal width;
        private BigDecimal height;
        private String label;
    }

    @Data
    public static class Spot {
        private Long id;
        private String code;
        private BigDecimal x;
        private BigDecimal y;
        private BigDecimal width;
        private BigDecimal height;
        private String type;
        private String nodeCode;
        private Integer nearElevator;
        private String positionDesc;
    }
}
