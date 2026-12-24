package com.backend.backend_system.dto.app;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * 移动端：车场快照（App 每 5 秒轮询一次）。
 *
 * 空字段不参与序列化，客户端会保留本地室内地图中的默认值（距离、标签、入口名等）。
 */
@Data
@AllArgsConstructor
public class AppSnapshotResponse {

    private long serverTime;
    private List<Lot> lots;
    private List<AppReservationDto> reservations;

    @Data
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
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
        private Boolean navEnabled;
        private List<Floor> floors;
    }

    @Data
    @AllArgsConstructor
    public static class Floor {
        private String id;
        private String name;
        private int totalSpots;
        private int freeSpots;
        private List<Spot> spots;
    }

    @Data
    @AllArgsConstructor
    public static class Spot {
        private String id;
        private String code;
        private String status;
    }
}
