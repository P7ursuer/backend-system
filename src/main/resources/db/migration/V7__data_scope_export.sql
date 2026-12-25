-- =====================================================================
-- V7 车场数据权限与全站导出
-- 适用：已执行过 data.sql 的存量库
-- 幂等：可重复执行，已存在的表/菜单/角色关联会自动跳过
-- =====================================================================
USE parking_lot;

-- 管理员 ↔ 停车场 授权关系（未绑定任何车场的账号保持全量可见）
CREATE TABLE IF NOT EXISTS sys_user_lot (
    user_id BIGINT NOT NULL COMMENT '管理员账号',
    lot_id  BIGINT NOT NULL COMMENT '停车场',
    PRIMARY KEY (user_id, lot_id)
) ENGINE=InnoDB COMMENT='管理员车场数据权限';

-- 全站导出（列表页导出按钮）
INSERT IGNORE INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, sort, visible, status)
VALUES (148, 85, '数据导出', 'F', NULL, NULL, 'export:data', NULL, 5, 0, 0);

-- 超级管理员与运营管理员默认可用
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES (1, 148), (2, 148);
