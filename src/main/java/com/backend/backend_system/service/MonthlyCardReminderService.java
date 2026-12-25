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

    /** 把已过到期时间的生效月卡置为过期，返回本次归档数量 */
    @Transactional
    public int expireOverdue() {
        return monthlyCardMapper.expireOverdue(LocalDateTime.now());
    }

    /** 生成临期与过期提醒，唯一键保证不重复 */
    @Transactional
    public int generateReminders() {
        int expiring = reminderMapper.insertExpiring(remindDays);
        int expired = reminderMapper.insertExpired(Math.max(remindDays, 30));
        return expiring + expired;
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
