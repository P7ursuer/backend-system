package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 月租卡到期提醒：card_id + remind_type + end_time 唯一，同一周期只提醒一次。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MonthlyCardReminder extends BaseEntity {

    private Long cardId;
    private String plateNo;
    /** EXPIRING即将到期 / EXPIRED已过期 */
    private String remindType;
    private Integer daysLeft;
    private LocalDateTime endTime;
    /** UNREAD未处理 / HANDLED已处理 */
    private String status;
    private String handleBy;
    private LocalDateTime handleTime;
}
