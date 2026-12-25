package com.backend.backend_system.service;

import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.entity.MonthlyCard;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 月租卡维护编排：先自动续费，再归档过期，最后生成到期提醒。
 * 每张卡的续费单独走 MonthlyCardRenewService 的事务，单张失败不影响其它月卡。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MonthlyCardMaintenanceService {

    private final MonthlyCardRenewService renewService;
    private final MonthlyCardReminderService reminderService;

    public Map<String, Integer> runScan() {
        int renewed = 0;
        int failed = 0;
        for (MonthlyCard card : renewService.dueCards()) {
            try {
                renewService.renew(card.getId(), "AUTO");
                renewed++;
            } catch (BusinessException e) {
                // 同周期已续费或卡已退订：跳过，不重复记失败
                log.debug("月卡 {} 自动续费跳过：{}", card.getPlateNo(), e.getMessage());
            } catch (Exception e) {
                failed++;
                log.warn("月卡 {} 自动续费失败：{}", card.getPlateNo(), e.getMessage());
                renewService.recordFailure(card.getId(), e.getMessage());
            }
        }
        int expired = reminderService.expireOverdue();
        int reminders = reminderService.generateReminders();
        if (renewed > 0 || failed > 0 || expired > 0 || reminders > 0) {
            log.info("月卡维护完成：续费 {} 张，失败 {} 张，过期归档 {} 张，新增提醒 {} 条",
                    renewed, failed, expired, reminders);
        }
        Map<String, Integer> result = new LinkedHashMap<>();
        result.put("renewed", renewed);
        result.put("failed", failed);
        result.put("expired", expired);
        result.put("reminders", reminders);
        return result;
    }
}
