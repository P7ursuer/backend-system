package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.MonthlyCardReminder;
import com.backend.backend_system.mapper.MonthlyCardMapper;
import com.backend.backend_system.mapper.MonthlyCardReminderMapper;
import com.backend.backend_system.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 月租卡到期处理：过期归档 + 生成到期提醒（同一张卡同一到期周期只提醒一次）。
 */
@Service
@RequiredArgsConstructor
public class MonthlyCardReminderService {

    /** 到期前多少天开始提醒 */
    @Value("${monthly.remind.days:7}")
    private int remindDays;

    private final MonthlyCardMapper monthlyCardMapper;
    private final MonthlyCardReminderMapper reminderMapper;
    private final com.backend.backend_system.mapper.AppUserVehicleMapper appUserVehicleMapper;
    private final com.backend.backend_system.mapper.AppNoticeMapper appNoticeMapper;

    /** 把已过到期时间的生效月卡置为过期，返回本次归档数量 */
    @Transactional
    public int expireOverdue() {
        return monthlyCardMapper.expireOverdue(LocalDateTime.now());
    }

    /** 生成临期与过期提醒，唯一键保证不重复；同时给车主写站内消息 */
    @Transactional
    public int generateReminders() {
        int expiring = reminderMapper.insertExpiring(remindDays);
        int expired = reminderMapper.insertExpired(Math.max(remindDays, 30));
        pushAppNotices();
        return expiring + expired;
    }

    /** 月卡到期站内消息：同一张卡同一到期日只推送一次 */
    private void pushAppNotices() {
        LocalDateTime now = LocalDateTime.now();
        for (com.backend.backend_system.entity.MonthlyCard card :
                monthlyCardMapper.selectEndingBetween(now.minusDays(30), now.plusDays(remindDays))) {
            com.backend.backend_system.entity.AppUserVehicle binding =
                    appUserVehicleMapper.findByPlate(card.getPlateNo());
            if (binding == null || card.getEndTime() == null) {
                continue;
            }
            String related = "MC" + card.getId() + "-" + card.getEndTime().toLocalDate();
            try {
                if (appNoticeMapper.countByRelated(binding.getUserId(), "MONTHLY_EXPIRING", related) > 0) {
                    continue;
                }
                boolean expired = card.getEndTime().isBefore(now);
                com.backend.backend_system.entity.AppNotice notice =
                        new com.backend.backend_system.entity.AppNotice();
                notice.setUserId(binding.getUserId());
                notice.setNoticeType("MONTHLY_EXPIRING");
                notice.setTitle(expired ? "月卡已过期" : "月卡即将到期");
                notice.setContent(card.getPlateNo() + " 的" + ("YEAR".equals(card.getCardType()) ? "年卡" : "月卡")
                        + (expired ? "已于 " : "将于 ") + card.getEndTime().toLocalDate()
                        + (expired ? " 到期，请尽快续费" : " 到期，可提前续费或开启自动续费"));
                notice.setRelatedNo(related);
                notice.setReadFlag(0);
                appNoticeMapper.insert(notice);
            } catch (RuntimeException ignored) {
                // 通知失败不影响提醒生成
            }
        }
    }

    public PageResult<MonthlyCardReminder> page(String plateNo, String remindType, String status,
                                                PageQuery pageQuery) {
        return PageResult.of(reminderMapper.count(plateNo, remindType, status),
                reminderMapper.selectPage(plateNo, remindType, status,
                        pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public long unreadCount() {
        return reminderMapper.countUnread();
    }

    public void handle(Long id) {
        MonthlyCardReminder reminder = reminderMapper.findById(id);
        if (reminder == null) {
            throw new BusinessException("提醒不存在");
        }
        if ("HANDLED".equals(reminder.getStatus())) {
            return;
        }
        reminderMapper.markHandled(id, "HANDLED", SecurityUtils.getUsername(), LocalDateTime.now());
    }
}
