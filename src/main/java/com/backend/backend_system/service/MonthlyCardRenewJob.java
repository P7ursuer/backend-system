package com.backend.backend_system.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 月租卡维护任务：每 10 分钟执行一次自动续费、过期归档与到期提醒。
 * 与预约释放任务相同，采用固定延迟，避免上一次未结束时重复触发。
 */
@Component
@RequiredArgsConstructor
public class MonthlyCardRenewJob {

    private final MonthlyCardMaintenanceService maintenanceService;

    @Scheduled(fixedDelay = 600_000L, initialDelay = 45_000L)
    public void scan() {
        maintenanceService.runScan();
    }
}
