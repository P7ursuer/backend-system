-- =====================================================================
-- V2 室内导航资产配置迁移
-- 适用：已执行过 schema.sql 的存量库；空库直接执行最新 schema.sql 即可
-- 幂等：可重复执行，已存在的列/表会自动跳过
-- =====================================================================
USE parking_lot;

DROP PROCEDURE IF EXISTS add_column_if_missing;
DELIMITER $$
CREATE PROCEDURE add_column_if_missing(
    IN p_table VARCHAR(64),
    IN p_column VARCHAR(64),
    IN p_definition VARCHAR(512)
)
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = p_table AND COLUMN_NAME = p_column
    ) THEN
        SET @ddl = CONCAT('ALTER TABLE `', p_table, '` ADD COLUMN `', p_column, '` ', p_definition);
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

-- ---------------------------------------------------------------- 车场扩展
CALL add_column_if_missing('parking_lot', 'price_description', 'VARCHAR(255) DEFAULT NULL COMMENT ''面向 App 的价格说明''');
CALL add_column_if_missing('parking_lot', 'tags', 'VARCHAR(255) DEFAULT NULL COMMENT ''面向 App 的标签，竖线分隔''');
CALL add_column_if_missing('parking_lot', 'entrance_name', 'VARCHAR(64) DEFAULT NULL COMMENT ''室外导航终点入口名称''');
CALL add_column_if_missing('parking_lot', 'geo_fence_meters', 'INT NOT NULL DEFAULT 50 COMMENT ''到达电子围栏半径（米）''');
CALL add_column_if_missing('parking_lot', 'entry_floor_id', 'VARCHAR(32) DEFAULT NULL COMMENT ''入口楼层（对应 area_code）''');
CALL add_column_if_missing('parking_lot', 'nav_enabled', 'TINYINT NOT NULL DEFAULT 0 COMMENT ''是否已配置室内导航 0否 1是''');
CALL add_column_if_missing('parking_lot', 'rev', 'BIGINT NOT NULL DEFAULT 0 COMMENT ''配置版本号''');
CALL add_column_if_missing('parking_lot', 'deleted', 'TINYINT NOT NULL DEFAULT 0 COMMENT ''逻辑删除 0正常 1删除''');

-- ---------------------------------------------------------------- 楼层扩展
CALL add_column_if_missing('parking_area', 'plan_width_px', 'INT DEFAULT NULL COMMENT ''平面图像素宽''');
CALL add_column_if_missing('parking_area', 'plan_height_px', 'INT DEFAULT NULL COMMENT ''平面图像素高''');
CALL add_column_if_missing('parking_area', 'meters_per_px', 'DECIMAL(8,4) DEFAULT NULL COMMENT ''比例尺：1 像素对应的米数''');
CALL add_column_if_missing('parking_area', 'entry_node_code', 'VARCHAR(32) DEFAULT NULL COMMENT ''楼层入口节点编码''');
CALL add_column_if_missing('parking_area', 'exit_node_code', 'VARCHAR(32) DEFAULT NULL COMMENT ''楼层出口节点编码''');
CALL add_column_if_missing('parking_area', 'nav_status', 'VARCHAR(16) NOT NULL DEFAULT ''DRAFT'' COMMENT ''导航配置状态''');
CALL add_column_if_missing('parking_area', 'rev', 'BIGINT NOT NULL DEFAULT 0 COMMENT ''配置版本号''');
CALL add_column_if_missing('parking_area', 'deleted', 'TINYINT NOT NULL DEFAULT 0 COMMENT ''逻辑删除 0正常 1删除''');

-- ---------------------------------------------------------------- 车位扩展
CALL add_column_if_missing('parking_space', 'width', 'DECIMAL(6,2) DEFAULT NULL COMMENT ''车位图元宽度（米）''');
CALL add_column_if_missing('parking_space', 'height', 'DECIMAL(6,2) DEFAULT NULL COMMENT ''车位图元高度（米）''');
CALL add_column_if_missing('parking_space', 'near_elevator', 'TINYINT NOT NULL DEFAULT 0 COMMENT ''是否近电梯''');
CALL add_column_if_missing('parking_space', 'position_desc', 'VARCHAR(128) DEFAULT NULL COMMENT ''位置描述文案''');
CALL add_column_if_missing('parking_space', 'node_code', 'VARCHAR(32) DEFAULT NULL COMMENT ''绑定的路网节点编码''');
CALL add_column_if_missing('parking_space', 'rev', 'BIGINT NOT NULL DEFAULT 0 COMMENT ''配置版本号''');
CALL add_column_if_missing('parking_space', 'deleted', 'TINYINT NOT NULL DEFAULT 0 COMMENT ''逻辑删除 0正常 1删除''');

-- ---------------------------------------------------------------- 车主最近登录时间
CALL add_column_if_missing('app_user', 'last_login_time', 'DATETIME DEFAULT NULL COMMENT ''最近登录时间''');

DROP PROCEDURE IF EXISTS add_column_if_missing;

-- ---------------------------------------------------------------- 新增配置表
CREATE TABLE IF NOT EXISTS indoor_node (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    area_id     BIGINT       NOT NULL COMMENT '所属区域/楼层',
    node_code   VARCHAR(32)  NOT NULL COMMENT '楼层内唯一编码',
    node_type   VARCHAR(16)  NOT NULL COMMENT 'CORRIDOR/SPOT/ENTRANCE/EXIT/ELEVATOR/STAIRS/POI',
    x           DECIMAL(10,2) NOT NULL COMMENT '平面图 X（米）',
    y           DECIMAL(10,2) NOT NULL COMMENT '平面图 Y（米）',
    space_id    BIGINT       DEFAULT NULL COMMENT 'SPOT 类型时关联车位',
    label       VARCHAR(64)  DEFAULT NULL COMMENT '展示名称',
    rev         BIGINT       NOT NULL DEFAULT 0,
    deleted     TINYINT      NOT NULL DEFAULT 0,
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_area_node (area_id, node_code),
    UNIQUE KEY uk_space_node (space_id),
    KEY idx_area_type (area_id, node_type)
) ENGINE=InnoDB COMMENT='室内路网节点';

CREATE TABLE IF NOT EXISTS indoor_edge (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    area_id      BIGINT      NOT NULL,
    from_node_id BIGINT      NOT NULL,
    to_node_id   BIGINT      NOT NULL,
    distance_m   DECIMAL(8,2) DEFAULT NULL COMMENT '为空时按节点坐标计算',
    rev          BIGINT      NOT NULL DEFAULT 0,
    deleted      TINYINT     NOT NULL DEFAULT 0,
    create_time  DATETIME    DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_edge (area_id, from_node_id, to_node_id),
    KEY idx_from (from_node_id),
    KEY idx_to (to_node_id)
) ENGINE=InnoDB COMMENT='室内有向路网边';

CREATE TABLE IF NOT EXISTS beacon (
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    area_id        BIGINT      NOT NULL COMMENT '安装楼层',
    uuid           CHAR(36)    NOT NULL COMMENT 'iBeacon UUID',
    major          INT         NOT NULL,
    minor          INT         NOT NULL,
    x              DECIMAL(10,2) NOT NULL,
    y              DECIMAL(10,2) NOT NULL,
    tx_power       INT         NOT NULL DEFAULT -59 COMMENT '1 米参考 RSSI',
    install_height DECIMAL(5,2) DEFAULT NULL COMMENT '安装高度（米）',
    battery        INT         DEFAULT NULL COMMENT '电量百分比',
    status         VARCHAR(16) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE/LOW_BATTERY/OFFLINE',
    last_seen_time DATETIME    DEFAULT NULL,
    rev            BIGINT      NOT NULL DEFAULT 0,
    deleted        TINYINT     NOT NULL DEFAULT 0,
    create_time    DATETIME    DEFAULT CURRENT_TIMESTAMP,
    update_time    DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_beacon (uuid, major, minor),
    KEY idx_area (area_id)
) ENGINE=InnoDB COMMENT='室内蓝牙信标台账';

CREATE TABLE IF NOT EXISTS indoor_landmark (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    area_id    BIGINT      NOT NULL,
    type       VARCHAR(16) NOT NULL COMMENT 'ENTRANCE/EXIT/ELEVATOR/STAIRS/PILLAR/POI',
    x          DECIMAL(10,2) NOT NULL,
    y          DECIMAL(10,2) NOT NULL,
    width      DECIMAL(6,2) DEFAULT NULL,
    height     DECIMAL(6,2) DEFAULT NULL,
    label      VARCHAR(64) DEFAULT NULL,
    rev        BIGINT      NOT NULL DEFAULT 0,
    deleted    TINYINT     NOT NULL DEFAULT 0,
    create_time DATETIME   DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME   DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_area (area_id)
) ENGINE=InnoDB COMMENT='楼层设施标注';

CREATE TABLE IF NOT EXISTS sync_rev_counter (
    id          TINYINT NOT NULL DEFAULT 1,
    current_rev BIGINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='全局配置版本计数器';

INSERT INTO sync_rev_counter (id, current_rev)
SELECT 1, 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sync_rev_counter WHERE id = 1);

-- ---------------------------------------------------------------- 配置变更权限点
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, sort, visible, status)
SELECT * FROM (
    SELECT 130 AS id, 0 AS parent_id, '导航配置' AS menu_name, 'M' AS menu_type, '/indoor' AS path,
           NULL AS component, NULL AS perms, 'map-location' AS icon, 6 AS sort, 0 AS visible, 0 AS status
    UNION ALL SELECT 131, 130, '室内地图', 'C', '/indoor/map', 'indoor/map/index', 'indoor:map:edit', 'map-location', 1, 0, 0
    UNION ALL SELECT 132, 131, '平面图维护', 'F', NULL, NULL, 'indoor:map:edit', NULL, 1, 0, 0
    UNION ALL SELECT 133, 131, '路网维护', 'F', NULL, NULL, 'indoor:graph:edit', NULL, 2, 0, 0
    UNION ALL SELECT 134, 131, '发布导航', 'F', NULL, NULL, 'indoor:graph:publish', NULL, 3, 0, 0
    UNION ALL SELECT 135, 130, '信标管理', 'C', '/indoor/beacon', 'indoor/beacon/index', 'beacon:list', 'guide', 2, 0, 0
    UNION ALL SELECT 136, 135, '信标维护', 'F', NULL, NULL, 'beacon:edit', NULL, 1, 0, 0
    UNION ALL SELECT 137, 135, '信标导入', 'F', NULL, NULL, 'beacon:import', NULL, 2, 0, 0
    UNION ALL SELECT 140, 0, '运营中心', 'M', '/operation', NULL, NULL, 'user', 9, 0, 0
    UNION ALL SELECT 141, 140, '车主账号', 'C', '/operation/app-user', 'operation/appUser/index', 'appUser:list', 'user', 1, 0, 0
    UNION ALL SELECT 142, 141, '禁用车主', 'F', NULL, NULL, 'appUser:disable', NULL, 1, 0, 0
    UNION ALL SELECT 143, 140, '车位预约', 'C', '/operation/reservation', 'operation/reservation/index', 'reservation:list', 'ticket', 2, 0, 0
    UNION ALL SELECT 144, 143, '强制取消', 'F', NULL, NULL, 'reservation:forceCancel', NULL, 1, 0, 0
    UNION ALL SELECT 145, 141, '车主列表', 'F', NULL, NULL, 'appUser:list', NULL, 0, 0, 0
    UNION ALL SELECT 146, 143, '预约列表', 'F', NULL, NULL, 'reservation:list', NULL, 0, 0, 0
) AS seed
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE id = 130);

-- 运营管理员默认拥有新权限点（发布权限仍只给超级管理员）
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 2, m.id FROM sys_menu m
WHERE m.id IN (130, 131, 132, 133, 135, 136, 137, 140, 141, 142, 143, 144, 145, 146)
  AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id = 2 AND rm.menu_id = m.id);

-- 超级管理员拥有全部菜单（含新权限点）
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, m.id FROM sys_menu m
WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id = 1 AND rm.menu_id = m.id);
