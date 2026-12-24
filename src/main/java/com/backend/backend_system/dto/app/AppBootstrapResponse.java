package com.backend.backend_system.dto.app;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 移动端配置包：车场、楼层、车位几何、路网、设施、信标。
 *
 * 只由管理端配置写入，App 只读；rev 与全局配置版本一致。
 */
@Data
public class AppBootstrapResponse {

    private long rev;
    /** true 表示完整包（客户端应整体替换本地配置） */
    private boolean full;
    private long serverTime;
    /** 预约保留时长（分钟），由服务端配置下发 */
    private int reservationHoldMinutes = 30;
    private List<Lot> lots = new ArrayList<>();
    private Removed removed = new Removed();

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Lot {
        private String id;
        private String name;
        private String address;
        private String openHours;
        private String priceDescription;
        private List<String> tags;
        private Double latitude;
        private Double longitude;
        private String entranceName;
        private Integer geoFenceMeters;
        private String entryFloorId;
        private boolean navEnabled;
        private List<Floor> floors = new ArrayList<>();
    }

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Floor {
        private String id;
        private String name;
        private int sort;
        private Plan plan;
        private String entryNodeCode;
        private String exitNodeCode;
        private String navStatus;
        private List<Spot> spots = new ArrayList<>();
        private List<Node> nodes = new ArrayList<>();
        private List<Edge> edges = new ArrayList<>();
        private List<Landmark> landmarks = new ArrayList<>();
        private List<BeaconDto> beacons = new ArrayList<>();
    }

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Plan {
        private String imageUrl;
        private Integer widthPx;
        private Integer heightPx;
        private Double metersPerPx;
    }

    @Data
    public static class Spot {
        private String id;
        private String code;
        private double x;
        private double y;
        private double width;
        private double height;
        private String type;
        private boolean nearElevator;
        private String positionDesc;
        private String nodeCode;
        private String status;
    }

    @Data
    public static class Node {
        private String code;
        private String type;
        private double x;
        private double y;
        private String spotCode;
        private String label;
    }

    @Data
    public static class Edge {
        private String from;
        private String to;
        private Double distanceM;
    }

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Landmark {
        private String type;
        private double x;
        private double y;
        private Double width;
        private Double height;
        private String label;
    }

    @Data
    public static class BeaconDto {
        private String uuid;
        private int major;
        private int minor;
        private double x;
        private double y;
        private int txPower;
    }

    @Data
    public static class Removed {
        private List<String> lotIds = new ArrayList<>();
        private List<String> areaIds = new ArrayList<>();
        private List<String> spaceIds = new ArrayList<>();
        private List<String> nodeCodes = new ArrayList<>();
        private List<String> beaconKeys = new ArrayList<>();
    }
}
