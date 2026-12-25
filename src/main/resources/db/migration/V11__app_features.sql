-- ---------------------------------------------------------------------
-- V11：App 端功能补齐
-- 1) 站内消息：预约到期、支付成功、月卡到期、退款/开票结果
-- 2) 发票申请：订单维度一张，后台开票/驳回
-- 3) 月卡自助开卡价格：写入 sys_config 默认值（已存在时不覆盖）
-- ---------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS app_notice (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT      NOT NULL COMMENT '车主账号',
    notice_type VARCHAR(32) NOT NULL COMMENT '类型 PAY_SUCCESS/RESERVATION_EXPIRED/MONTHLY_EXPIRING/REFUND/INVOICE/SYSTEM',
    title       VARCHAR(128) NOT NULL COMMENT '标题',
    content     VARCHAR(512) DEFAULT NULL COMMENT '正文',
    related_no  VARCHAR(64) DEFAULT NULL COMMENT '关联单号（订单号/预约号/月卡号）',
    read_flag   TINYINT     NOT NULL DEFAULT 0 COMMENT '是否已读 0未读 1已读',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_read (user_id, read_flag),
    KEY idx_user_time (user_id, create_time)
) ENGINE=InnoDB COMMENT='App 站内消息';

CREATE TABLE IF NOT EXISTS invoice_request (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT       NOT NULL COMMENT '车主账号',
    order_no    VARCHAR(64)  NOT NULL COMMENT '订单号',
    plate_no    VARCHAR(16)  DEFAULT NULL COMMENT '车牌号',
    amount      DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '开票金额',
    title_type  VARCHAR(16)  NOT NULL DEFAULT 'PERSONAL' COMMENT '抬头类型 PERSONAL个人/COMPANY单位',
    title_name  VARCHAR(128) NOT NULL COMMENT '发票抬头',
    tax_no      VARCHAR(32)  DEFAULT NULL COMMENT '纳税人识别号',
    email       VARCHAR(128) DEFAULT NULL COMMENT '接收邮箱',
    status      VARCHAR(16)  NOT NULL DEFAULT 'PENDING' COMMENT '状态 PENDING待开票/ISSUED已开票/REJECTED已驳回',
    remark      VARCHAR(255) DEFAULT NULL COMMENT '备注/驳回原因',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user (user_id),
    KEY idx_status (status)
) ENGINE=InnoDB COMMENT='App 发票申请';

INSERT IGNORE INTO sys_config (config_name, config_key, config_value, remark)
VALUES ('月卡价格（元/月）', 'monthly.card.price.month', '200', 'App 自助开卡时按月计费价格');
INSERT IGNORE INTO sys_config (config_name, config_key, config_value, remark)
VALUES ('年卡价格（元/年）', 'monthly.card.price.year', '2000', 'App 自助开卡时按年计费价格');
