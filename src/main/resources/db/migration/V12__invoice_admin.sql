-- ---------------------------------------------------------------------
-- V12：发票管理（后台处置 App 开票申请）
-- 1) 新增「计费订单 → 发票管理」菜单与「开票处理」按钮权限
-- 2) 授权运营管理员（role 2）与超级管理员（role 1）
-- 注意：菜单 id 149 已被「月卡续费」占用，这里使用 151/152
-- ---------------------------------------------------------------------

INSERT IGNORE INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, sort, visible, status) VALUES
(151, 80, '发票管理', 'C', '/fee/invoice', 'fee/invoice/index', 'invoice:list', 'ticket', 5, 0, 0),
(152, 151, '开票处理', 'F', NULL, NULL, 'invoice:issue', NULL, 1, 0, 0);

INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES (2, 151), (2, 152);

-- 超级管理员补齐新增菜单
INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu WHERE id IN (151, 152);
