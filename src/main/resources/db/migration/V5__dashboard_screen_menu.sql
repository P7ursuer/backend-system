-- =====================================================================
-- V5 数据大屏菜单
-- 适用：已执行过 data.sql 的存量库，补充「数据看板 › 实时大屏」菜单与权限
-- 幂等：可重复执行，已存在的菜单/角色关联会自动跳过
-- =====================================================================
USE parking_lot;

INSERT IGNORE INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, sort, visible, status)
VALUES (123, 120, '实时大屏', 'C', '/dashboard/screen', 'dashboard/screen', 'dashboard:screen', 'fullscreen', 3, 0, 0);

-- 超级管理员与运营管理员默认可见
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES (1, 123), (2, 123);
