-- =====================================================================
-- 老库升级脚本：为已初始化过的 parking_lot 库补充移动端支持
-- 说明：全新部署直接执行 schema.sql + data.sql 即可，无需本脚本；
--       本脚本只需在旧库上执行一次。
-- =====================================================================
USE parking_lot;

ALTER TABLE parking_lot
    ADD COLUMN lot_code VARCHAR(32) DEFAULT NULL COMMENT '车场编码（移动端对接）' AFTER id,
    ADD UNIQUE KEY uk_lot_code (lot_code);

UPDATE parking_lot SET lot_code = 'zhongxin' WHERE id = 1 AND lot_code IS NULL;

CREATE TABLE IF NOT EXISTS app_user (
    id           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    phone        VARCHAR(16) NOT NULL COMMENT '手机号',
    nickname     VARCHAR(64) DEFAULT NULL COMMENT '昵称',
    login_method VARCHAR(16) NOT NULL DEFAULT 'PHONE' COMMENT '登录方式 PHONE/WECHAT',
    status       TINYINT     NOT NULL DEFAULT 0 COMMENT '状态 0正常 1停用',
    create_time  DATETIME    DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_phone (phone)
) ENGINE=InnoDB COMMENT='移动端车主账号';

CREATE TABLE IF NOT EXISTS app_session (
    token       VARCHAR(64) NOT NULL COMMENT '登录令牌',
    user_id     BIGINT      NOT NULL COMMENT '车主',
    expires_at  DATETIME    NOT NULL COMMENT '过期时间',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (token),
    KEY idx_user (user_id)
) ENGINE=InnoDB COMMENT='移动端登录会话';

CREATE TABLE IF NOT EXISTS space_reservation (
    id              VARCHAR(36) NOT NULL COMMENT '预约编号',
    user_id         BIGINT      NOT NULL COMMENT '车主',
    lot_id          BIGINT      NOT NULL COMMENT '停车场',
    area_id         BIGINT      DEFAULT NULL COMMENT '区域/楼层',
    space_id        BIGINT      NOT NULL COMMENT '车位',
    lot_name        VARCHAR(128) DEFAULT NULL COMMENT '车场名称快照',
    floor_name      VARCHAR(64) DEFAULT NULL COMMENT '楼层名称快照',
    space_no        VARCHAR(32) DEFAULT NULL COMMENT '车位编号快照',
    status          VARCHAR(16) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE预约中/CANCELLED已取消/EXPIRED已超时/ARRIVED已到达',
    created_at      DATETIME    NOT NULL COMMENT '创建时间',
    expires_at      DATETIME    NOT NULL COMMENT '保留截止时间',
    arrived_at      DATETIME    DEFAULT NULL COMMENT '到达时间',
    active_user_id  BIGINT GENERATED ALWAYS AS (IF(status = 'ACTIVE', user_id, NULL)) STORED COMMENT '仅 ACTIVE 参与唯一约束',
    active_space_id BIGINT GENERATED ALWAYS AS (IF(status = 'ACTIVE', space_id, NULL)) STORED COMMENT '仅 ACTIVE 参与唯一约束',
    PRIMARY KEY (id),
    UNIQUE KEY uk_active_user (active_user_id),
    UNIQUE KEY uk_active_space (active_space_id),
    KEY idx_user_time (user_id, created_at),
    KEY idx_space (space_id)
) ENGINE=InnoDB COMMENT='车位预约';
