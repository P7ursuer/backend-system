-- =====================================================================
-- V6 支付确认收款与月卡放行
-- 适用：已执行过 data.sql 的存量库，补充「确认收款」权限与月卡支付渠道字典
-- 幂等：可重复执行，已存在的菜单/角色关联/字典会自动跳过
-- =====================================================================
USE parking_lot;

-- 停车订单 › 确认收款（后台人工确认现金/线下收款）
INSERT IGNORE INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, sort, visible, status)
VALUES (147, 85, '确认收款', 'F', NULL, NULL, 'payment:confirm', NULL, 4, 0, 0);

-- 超级管理员与运营管理员默认可用
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES (1, 147), (2, 147);

-- 月卡车辆出场自动完成支付时使用的渠道
INSERT IGNORE INTO sys_dict_data (id, dict_type, dict_label, dict_value, sort, status)
VALUES (55, 'pay_channel', '月卡', 'MONTHLY', 6, 0);
