package com.backend.backend_system.dto.app;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 移动端状态包：只含车位状态，支持 ETag / 304
 */
@Data
public class AppStatusResponse {

    private long rev;
    private long serverTime;
    private List<SpotStatus> spots = new ArrayList<>();

    @Data
    public static class SpotStatus {
        private String id;
        private String status;

        public SpotStatus(String id, String status) {
            this.id = id;
            this.status = status;
        }
    }
}
