package com.backend.backend_system.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * App 站内消息：预约到期、支付成功、月卡到期等服务器侧通知。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AppNotice extends BaseEntity {

    private Long userId;
    private String noticeType;
    private String title;
    private String content;
    private String relatedNo;
    private Integer readFlag;
}
