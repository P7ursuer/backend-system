package com.backend.backend_system.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 预约超时释放：每分钟兜底执行一次，保证无人轮询时过期预约也能释放车位与唯一索引。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReservationExpiryJob {

    private final ReservationReleaseService releaseService;

    @Scheduled(fixedDelay = 60_000L, initialDelay = 10_000L)
    public void releaseExpired() {
        int expired = releaseService.releaseExpired();
        if (expired > 0) {
            log.info("预约超时释放 {} 条", expired);
        }
    }
}
