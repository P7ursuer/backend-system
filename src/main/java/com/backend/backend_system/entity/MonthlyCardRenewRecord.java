package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 月租卡续费记录：每次续费一行，card_id + period_start 唯一。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MonthlyCardRenewRecord extends BaseEntity {

    private Long cardId;
    private String plateNo;
    private BigDecimal amount;
    private LocalDateTime periodStart;
    private LocalDateTime periodEnd;
    /** AUTO自动 / MANUAL人工 */
    private String source;
    /** SUCCESS成功 / FAILED失败 */
    private String status;
    private String payChannel;
    private String remark;
}
