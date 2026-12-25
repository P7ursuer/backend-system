-- =====================================================================
-- V8 月租卡自动续费与到期提醒
-- 适用：已执行过 data.sql 的存量库
-- 幂等：可重复执行，已存在的列/索引/表/菜单会自动跳过
-- =====================================================================
USE parking_lot;

-- 1. 自动续费开关（0关闭 1开启）
SET @col_exists := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'monthly_card' AND COLUMN_NAME = 'auto_renew');
SET @ddl := IF(@col_exists = 0,
    'ALTER TABLE monthly_card ADD COLUMN auto_renew TINYINT NOT NULL DEFAULT 0 COMMENT ''自动续费 0关闭 1开启'' AFTER status',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2. 到期扫描索引（续费任务与提醒任务按 状态+到期时间 过滤）
SET @idx_exists := (SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'monthly_card' AND INDEX_NAME = 'idx_status_end');
SET @ddl := IF(@idx_exists = 0,
    'ALTER TABLE monthly_card ADD KEY idx_status_end (status, end_time)',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 3. 续费记录：card_id + period_start + status 唯一，同一周期只能成功续费一次，
--    失败记录可保留多条用于排查（写入前会做去重）
CREATE TABLE IF NOT EXISTS monthly_card_renew_record (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    card_id      BIGINT       NOT NULL COMMENT '月租卡',
    plate_no     VARCHAR(16)  NOT NULL COMMENT '车牌号',
    amount       DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '续费金额',
    period_start DATETIME     NOT NULL COMMENT '本次续费生效起点',
    period_end   DATETIME     NOT NULL COMMENT '续费后到期时间',
    source       VARCHAR(16)  NOT NULL DEFAULT 'AUTO' COMMENT '来源 AUTO自动/MANUAL人工',
    status       VARCHAR(16)  NOT NULL DEFAULT 'SUCCESS' COMMENT '状态 SUCCESS成功/FAILED失败',
    pay_channel  VARCHAR(16)  DEFAULT NULL COMMENT '扣费渠道',
    remark       VARCHAR(255) DEFAULT NULL COMMENT '备注/失败原因',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_card_period_status (card_id, period_start, status),
    KEY idx_plate (plate_no)
) ENGINE=InnoDB COMMENT='月租卡续费记录';

-- 4. 到期提醒：card_id + 类型 + 到期时间 唯一，避免同一周期重复提醒
CREATE TABLE IF NOT EXISTS monthly_card_reminder (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    card_id     BIGINT      NOT NULL COMMENT '月租卡',
    plate_no    VARCHAR(16) NOT NULL COMMENT '车牌号',
    remind_type VARCHAR(16) NOT NULL COMMENT '类型 EXPIRING即将到期/EXPIRED已过期',
    days_left   INT         DEFAULT NULL COMMENT '剩余天数(已过期为负)',
    end_time    DATETIME    NOT NULL COMMENT '月卡到期时间',
    status      VARCHAR(16) NOT NULL DEFAULT 'UNREAD' COMMENT '状态 UNREAD未处理/HANDLED已处理',
    handle_by   VARCHAR(64) DEFAULT NULL COMMENT '处理人',
    handle_time DATETIME    DEFAULT NULL COMMENT '处理时间',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_card_type_end (card_id, remind_type, end_time),
    KEY idx_status (status)
) ENGINE=InnoDB COMMENT='月租卡到期提醒';

-- 5. 月卡续费权限
INSERT IGNORE INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, sort, visible, status)
VALUES (149, 69, '月卡续费', 'F', NULL, NULL, 'monthlyCard:renew', NULL, 4, 0, 0);

-- 超级管理员与运营管理员默认可用
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES (1, 149), (2, 149);
