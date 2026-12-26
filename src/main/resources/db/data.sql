-- =====================================================================
-- 停车场导航停车后台管理系统 - 初始化种子数据
-- 默认管理员账号：admin / admin123
-- =====================================================================
USE parking_lot;

-- ---------- 管理员账号 ----------
INSERT INTO sys_user (id, username, password, real_name, phone, email, status, remark, create_by) VALUES
(1, 'admin', '$2b$10$IME5v4OXRi5D.YNXuR5RlOmDS3m01xqwOYxy4rZKwPRBcdc4TdFkS', '超级管理员', '13800000000', 'admin@parking.com', 0, '系统内置超级管理员', 'system');

-- ---------- 角色 ----------
INSERT INTO sys_role (id, role_name, role_key, sort, status, data_scope, remark) VALUES
(1, '超级管理员', 'admin', 1, 0, 1, '拥有全部权限'),
(2, '运营管理员', 'operator', 2, 0, 2, '负责停车资源、设备、计费与异常处理');

INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- ---------- 菜单/权限 ----------
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, sort, visible, status) VALUES
-- 系统管理
(1, 0, '系统管理', 'M', '/system', NULL, NULL, 'setting', 1, 0, 0),
(2, 1, '用户管理', 'C', '/system/user', 'system/user/index', 'system:user:list', 'user', 1, 0, 0),
(3, 2, '用户新增', 'F', NULL, NULL, 'system:user:add', NULL, 1, 0, 0),
(4, 2, '用户编辑', 'F', NULL, NULL, 'system:user:edit', NULL, 2, 0, 0),
(5, 2, '用户删除', 'F', NULL, NULL, 'system:user:delete', NULL, 3, 0, 0),
(6, 2, '重置密码', 'F', NULL, NULL, 'system:user:resetPwd', NULL, 4, 0, 0),
(7, 2, '修改状态', 'F', NULL, NULL, 'system:user:changeStatus', NULL, 5, 0, 0),
(8, 1, '角色管理', 'C', '/system/role', 'system/role/index', 'system:role:list', 'peoples', 2, 0, 0),
(9, 8, '角色新增', 'F', NULL, NULL, 'system:role:add', NULL, 1, 0, 0),
(10, 8, '角色编辑', 'F', NULL, NULL, 'system:role:edit', NULL, 2, 0, 0),
(11, 8, '角色删除', 'F', NULL, NULL, 'system:role:delete', NULL, 3, 0, 0),
(12, 1, '菜单管理', 'C', '/system/menu', 'system/menu/index', 'system:menu:list', 'tree-table', 3, 0, 0),
(13, 12, '菜单新增', 'F', NULL, NULL, 'system:menu:add', NULL, 1, 0, 0),
(14, 12, '菜单编辑', 'F', NULL, NULL, 'system:menu:edit', NULL, 2, 0, 0),
(15, 12, '菜单删除', 'F', NULL, NULL, 'system:menu:delete', NULL, 3, 0, 0),
(16, 1, '字典管理', 'C', '/system/dict', 'system/dict/index', 'system:dict:list', 'dict', 4, 0, 0),
(17, 16, '字典新增', 'F', NULL, NULL, 'system:dict:add', NULL, 1, 0, 0),
(18, 16, '字典编辑', 'F', NULL, NULL, 'system:dict:edit', NULL, 2, 0, 0),
(19, 16, '字典删除', 'F', NULL, NULL, 'system:dict:delete', NULL, 3, 0, 0),
(20, 1, '操作日志', 'C', '/system/log', 'system/log/index', 'system:log:list', 'log', 5, 0, 0),
(21, 20, '日志删除', 'F', NULL, NULL, 'system:log:delete', NULL, 1, 0, 0),
(22, 1, '参数配置', 'C', '/system/config', 'system/config/index', 'system:config:list', 'edit', 6, 0, 0),
(23, 22, '参数新增', 'F', NULL, NULL, 'system:config:add', NULL, 1, 0, 0),
(24, 22, '参数编辑', 'F', NULL, NULL, 'system:config:edit', NULL, 2, 0, 0),
(25, 22, '参数删除', 'F', NULL, NULL, 'system:config:delete', NULL, 3, 0, 0),
-- 停车资源
(30, 0, '停车资源', 'M', '/lot', NULL, NULL, 'parking', 2, 0, 0),
(31, 30, '停车场管理', 'C', '/lot/list', 'lot/index', 'lot:list', 'building', 1, 0, 0),
(32, 31, '车场新增', 'F', NULL, NULL, 'lot:add', NULL, 1, 0, 0),
(33, 31, '车场编辑', 'F', NULL, NULL, 'lot:edit', NULL, 2, 0, 0),
(34, 31, '车场删除', 'F', NULL, NULL, 'lot:delete', NULL, 3, 0, 0),
(35, 30, '区域管理', 'C', '/lot/area', 'lot/area/index', 'area:list', 'guide', 2, 0, 0),
(36, 35, '区域新增', 'F', NULL, NULL, 'area:add', NULL, 1, 0, 0),
(37, 35, '区域编辑', 'F', NULL, NULL, 'area:edit', NULL, 2, 0, 0),
(38, 35, '区域删除', 'F', NULL, NULL, 'area:delete', NULL, 3, 0, 0),
(39, 30, '车位管理', 'C', '/lot/space', 'lot/space/index', 'space:list', 'grid', 3, 0, 0),
(40, 39, '车位新增', 'F', NULL, NULL, 'space:add', NULL, 1, 0, 0),
(41, 39, '车位编辑', 'F', NULL, NULL, 'space:edit', NULL, 2, 0, 0),
(42, 39, '车位删除', 'F', NULL, NULL, 'space:delete', NULL, 3, 0, 0),
(43, 39, '状态修改', 'F', NULL, NULL, 'space:status', NULL, 4, 0, 0),
(44, 39, '资源统计', 'F', NULL, NULL, 'space:stats', NULL, 5, 0, 0),
-- 设备管理
(50, 0, '设备管理', 'M', '/device', NULL, NULL, 'monitor', 3, 0, 0),
(51, 50, '设备列表', 'C', '/device/list', 'device/index', 'device:list', 'switch', 1, 0, 0),
(52, 51, '设备新增', 'F', NULL, NULL, 'device:add', NULL, 1, 0, 0),
(53, 51, '设备编辑', 'F', NULL, NULL, 'device:edit', NULL, 2, 0, 0),
(54, 51, '设备删除', 'F', NULL, NULL, 'device:delete', NULL, 3, 0, 0),
(55, 51, '远程开闸', 'F', NULL, NULL, 'device:openGate', NULL, 4, 0, 0),
(56, 51, '心跳上报', 'F', NULL, NULL, 'device:heartbeat', NULL, 5, 0, 0),
(57, 50, '设备告警', 'C', '/device/alarm', 'device/alarm/index', 'device:alarm', 'warning', 2, 0, 0),
-- 车辆管理
(60, 0, '车辆管理', 'M', '/vehicle', NULL, NULL, 'car', 4, 0, 0),
(61, 60, '车辆档案', 'C', '/vehicle/list', 'vehicle/index', 'vehicle:list', 'car', 1, 0, 0),
(62, 61, '车辆新增', 'F', NULL, NULL, 'vehicle:add', NULL, 1, 0, 0),
(63, 61, '车辆编辑', 'F', NULL, NULL, 'vehicle:edit', NULL, 2, 0, 0),
(64, 61, '车辆删除', 'F', NULL, NULL, 'vehicle:delete', NULL, 3, 0, 0),
(65, 60, '黑白名单', 'C', '/vehicle/list-type', 'vehicle/listtype/index', 'vehicleList:list', 'lock', 2, 0, 0),
(66, 65, '名单新增', 'F', NULL, NULL, 'vehicleList:add', NULL, 1, 0, 0),
(67, 65, '名单编辑', 'F', NULL, NULL, 'vehicleList:edit', NULL, 2, 0, 0),
(68, 65, '名单删除', 'F', NULL, NULL, 'vehicleList:delete', NULL, 3, 0, 0),
(69, 60, '月租卡管理', 'C', '/vehicle/monthly', 'vehicle/monthly/index', 'monthlyCard:list', 'post', 3, 0, 0),
(70, 69, '月卡新增', 'F', NULL, NULL, 'monthlyCard:add', NULL, 1, 0, 0),
(71, 69, '月卡编辑', 'F', NULL, NULL, 'monthlyCard:edit', NULL, 2, 0, 0),
(72, 69, '月卡删除', 'F', NULL, NULL, 'monthlyCard:delete', NULL, 3, 0, 0),
(149, 69, '月卡续费', 'F', NULL, NULL, 'monthlyCard:renew', NULL, 4, 0, 0),
(73, 60, '进出记录', 'C', '/vehicle/access', 'vehicle/access/index', 'accessRecord:list', 'log', 4, 0, 0),
(74, 73, '人工纠错', 'F', NULL, NULL, 'accessRecord:correct', NULL, 1, 0, 0),
-- 计费订单
(80, 0, '计费订单', 'M', '/fee', NULL, NULL, 'money', 5, 0, 0),
(81, 80, '计费规则', 'C', '/fee/rule', 'fee/rule/index', 'feeRule:list', 'form', 1, 0, 0),
(82, 81, '规则新增', 'F', NULL, NULL, 'feeRule:add', NULL, 1, 0, 0),
(83, 81, '规则编辑', 'F', NULL, NULL, 'feeRule:edit', NULL, 2, 0, 0),
(84, 81, '规则删除', 'F', NULL, NULL, 'feeRule:delete', NULL, 3, 0, 0),
(85, 80, '停车订单', 'C', '/fee/order', 'fee/order/index', 'order:list', 'list', 2, 0, 0),
(86, 85, '订单详情', 'F', NULL, NULL, 'order:detail', NULL, 1, 0, 0),
(87, 85, '生成订单', 'F', NULL, NULL, 'order:create', NULL, 2, 0, 0),
(88, 85, '补录订单', 'F', NULL, NULL, 'order:supplement', NULL, 3, 0, 0),
(147, 85, '确认收款', 'F', NULL, NULL, 'payment:confirm', NULL, 4, 0, 0),
(89, 80, '支付流水', 'C', '/fee/payment', 'fee/payment/index', 'payment:list', 'pay', 3, 0, 0),
(93, 89, '支付回调', 'F', NULL, NULL, 'payment:callback', NULL, 1, 0, 0),
(90, 80, '退款管理', 'C', '/fee/refund', 'fee/refund/index', 'refund:list', 'refund', 4, 0, 0),
(91, 90, '申请退款', 'F', NULL, NULL, 'refund:apply', NULL, 1, 0, 0),
(92, 90, '退款审批', 'F', NULL, NULL, 'refund:approve', NULL, 2, 0, 0),
-- 导航寻车
(100, 0, '导航寻车', 'M', '/nav', NULL, NULL, 'navigation', 6, 0, 0),
(101, 100, '余位服务', 'C', '/nav/available', 'nav/available', 'nav:available', 'guide', 1, 0, 0),
(102, 100, '反向寻车', 'C', '/nav/findCar', 'nav/findCar', 'nav:findCar', 'search', 2, 0, 0),
(103, 100, '车位推荐', 'C', '/nav/recommend', 'nav/recommend', 'nav:recommend', 'location', 3, 0, 0),
-- 异常处理
(110, 0, '异常处理', 'M', '/exception', NULL, NULL, 'bug', 7, 0, 0),
(111, 110, '异常记录', 'C', '/exception/list', 'exception/index', 'exception:list', 'warning', 1, 0, 0),
(112, 111, '异常处理', 'F', NULL, NULL, 'exception:handle', NULL, 1, 0, 0),
(113, 110, '人工放行', 'C', '/exception/openGate', 'exception/openGate', 'gate:open', 'unlock', 2, 0, 0),
(114, 110, '工单管理', 'C', '/exception/workOrder', 'exception/workOrder/index', 'workOrder:list', 'ticket', 3, 0, 0),
(115, 114, '工单处理', 'F', NULL, NULL, 'workOrder:handle', NULL, 1, 0, 0),
-- 数据看板
(120, 0, '数据看板', 'M', '/dashboard', NULL, NULL, 'chart', 8, 0, 0),
(121, 120, '运营总览', 'C', '/dashboard/overview', 'dashboard/overview', 'dashboard:overview', 'dashboard', 1, 0, 0),
(122, 120, '收入分析', 'C', '/dashboard/income', 'dashboard/income', 'dashboard:income', 'bar-chart', 2, 0, 0),
(123, 120, '实时大屏', 'C', '/dashboard/screen', 'dashboard/screen', 'dashboard:screen', 'fullscreen', 3, 0, 0),
-- 导航配置（室内资产）
(130, 0, '导航配置', 'M', '/indoor', NULL, NULL, 'map-location', 6, 0, 0),
(131, 130, '室内地图', 'C', '/indoor/map', 'indoor/map/index', 'indoor:map:edit', 'map-location', 1, 0, 0),
(132, 131, '平面图维护', 'F', NULL, NULL, 'indoor:map:edit', NULL, 1, 0, 0),
(133, 131, '路网维护', 'F', NULL, NULL, 'indoor:graph:edit', NULL, 2, 0, 0),
(134, 131, '发布导航', 'F', NULL, NULL, 'indoor:graph:publish', NULL, 3, 0, 0),
(135, 130, '信标管理', 'C', '/indoor/beacon', 'indoor/beacon/index', 'beacon:list', 'guide', 2, 0, 0),
(136, 135, '信标维护', 'F', NULL, NULL, 'beacon:edit', NULL, 1, 0, 0),
(137, 135, '信标导入', 'F', NULL, NULL, 'beacon:import', NULL, 2, 0, 0),
-- 运营中心（车主与预约）
(140, 0, '运营中心', 'M', '/operation', NULL, NULL, 'user', 9, 0, 0),
(141, 140, '车主账号', 'C', '/operation/app-user', 'operation/appUser/index', 'appUser:list', 'user', 1, 0, 0),
(142, 141, '禁用车主', 'F', NULL, NULL, 'appUser:disable', NULL, 1, 0, 0),
(143, 140, '车位预约', 'C', '/operation/reservation', 'operation/reservation/index', 'reservation:list', 'ticket', 2, 0, 0),
(144, 143, '强制取消', 'F', NULL, NULL, 'reservation:forceCancel', NULL, 1, 0, 0),
(145, 141, '车主列表', 'F', NULL, NULL, 'appUser:list', NULL, 0, 0, 0),
(146, 143, '预约列表', 'F', NULL, NULL, 'reservation:list', NULL, 0, 0, 0),
(148, 85, '数据导出', 'F', NULL, NULL, 'export:data', NULL, 5, 0, 0),
-- 发票管理（后台处置 App 开票申请）
(151, 80, '发票管理', 'C', '/fee/invoice', 'fee/invoice/index', 'invoice:list', 'ticket', 5, 0, 0),
(152, 151, '开票处理', 'F', NULL, NULL, 'invoice:issue', NULL, 1, 0, 0);

-- 运营管理员角色菜单（停车资源、设备、车辆、计费、导航、异常、看板）
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2,30),(2,31),(2,32),(2,33),(2,34),(2,35),(2,36),(2,37),(2,38),(2,39),(2,40),(2,41),(2,42),(2,43),(2,44),
(2,50),(2,51),(2,52),(2,53),(2,54),(2,55),(2,56),(2,57),
(2,60),(2,61),(2,62),(2,63),(2,64),(2,65),(2,66),(2,67),(2,68),(2,69),(2,70),(2,71),(2,72),(2,73),(2,74),
(2,80),(2,81),(2,82),(2,83),(2,84),(2,85),(2,86),(2,87),(2,88),(2,89),(2,90),(2,91),(2,92),(2,147),(2,148),
(2,100),(2,101),(2,102),(2,103),
(2,110),(2,111),(2,112),(2,113),(2,114),(2,115),
(2,120),(2,121),(2,122),(2,123),
-- 导航配置（发布权限仅超级管理员）
(2,130),(2,131),(2,132),(2,133),(2,135),(2,136),(2,137),
-- 运营中心
(2,140),(2,141),(2,142),(2,143),(2,144),(2,145),(2,146),
-- 发票管理
(2,151),(2,152);

-- 超级管理员拥有全部菜单
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu;

-- ---------- 字典 ----------
INSERT INTO sys_dict_type (id, dict_name, dict_type, status, remark) VALUES
(1, '车辆类别', 'vehicle_category', 0, '临停/月租/访客'),
(2, '车位类型', 'space_type', 0, NULL),
(3, '车位状态', 'space_status', 0, NULL),
(4, '设备类型', 'device_type', 0, NULL),
(5, '设备状态', 'device_status', 0, NULL),
(6, '支付渠道', 'pay_channel', 0, NULL),
(7, '异常类型', 'exception_type', 0, NULL),
(8, '卡类型', 'card_type', 0, NULL),
(9, '订单状态', 'order_status', 0, NULL),
(10, '名单类型', 'list_type', 0, NULL);

INSERT INTO sys_dict_data (id, dict_type, dict_label, dict_value, sort, status) VALUES
(1, 'vehicle_category', '临停车', 'TEMP', 1, 0),
(2, 'vehicle_category', '月租车', 'MONTHLY', 2, 0),
(3, 'vehicle_category', '访客车', 'VISITOR', 3, 0),
(10, 'space_type', '标准车位', 'STANDARD', 1, 0),
(11, 'space_type', '立体车位', 'MECHANICAL', 2, 0),
(12, 'space_type', '充电车位', 'CHARGING', 3, 0),
(13, 'space_type', '无障碍车位', 'ACCESSIBLE', 4, 0),
(14, 'space_type', 'VIP车位', 'VIP', 5, 0),
(20, 'space_status', '空闲', 'FREE', 1, 0),
(21, 'space_status', '占用', 'OCCUPIED', 2, 0),
(22, 'space_status', '故障', 'FAULT', 3, 0),
(23, 'space_status', '预留', 'RESERVED', 4, 0),
(30, 'device_type', '道闸', 'GATE', 1, 0),
(31, 'device_type', '摄像机', 'CAMERA', 2, 0),
(32, 'device_type', '地磁', 'SENSOR', 3, 0),
(33, 'device_type', '诱导屏', 'GUIDE_SCREEN', 4, 0),
(34, 'device_type', '充电桩', 'CHARGER', 5, 0),
(40, 'device_status', '在线', 'ONLINE', 1, 0),
(41, 'device_status', '离线', 'OFFLINE', 2, 0),
(42, 'device_status', '故障', 'FAULT', 3, 0),
(50, 'pay_channel', '微信', 'WECHAT', 1, 0),
(51, 'pay_channel', '支付宝', 'ALIPAY', 2, 0),
(52, 'pay_channel', 'ETC', 'ETC', 3, 0),
(53, 'pay_channel', '无感支付', 'NO_SENSE', 4, 0),
(54, 'pay_channel', '现金', 'CASH', 5, 0),
(55, 'pay_channel', '月卡', 'MONTHLY', 6, 0),
(60, 'exception_type', '无入场记录', 'NO_ENTRY', 1, 0),
(61, 'exception_type', '无牌车', 'NO_PLATE', 2, 0),
(62, 'exception_type', '跟车', 'FOLLOW', 3, 0),
(63, 'exception_type', '设备故障', 'EQUIP_FAULT', 4, 0),
(64, 'exception_type', '其他', 'OTHER', 5, 0),
(70, 'card_type', '月卡', 'MONTH', 1, 0),
(71, 'card_type', '年卡', 'YEAR', 2, 0),
(80, 'order_status', '待支付', 'UNPAID', 1, 0),
(81, 'order_status', '已支付', 'PAID', 2, 0),
(82, 'order_status', '已退款', 'REFUNDED', 3, 0),
(83, 'order_status', '已取消', 'CANCELLED', 4, 0),
(90, 'list_type', '白名单', 'WHITE', 1, 0),
(91, 'list_type', '黑名单', 'BLACK', 2, 0);

-- ---------- 示例业务数据 ----------
INSERT INTO parking_lot (id, lot_code, lot_name, address, longitude, latitude, business_hours, total_spaces, contact_phone, status, remark) VALUES
(1, 'zhongxin', '智慧停车·中心广场停车场', '中心广场B2层', 121.473701, 31.230416, '00:00-24:00', 5, '021-88886666', 0, '示例车场');

INSERT INTO parking_area (id, lot_id, area_name, area_code, floor_no, sort) VALUES
(1, 1, 'A区', 'A', 'B1', 1),
(2, 1, 'B区', 'B', 'B2', 2);

INSERT INTO parking_space (id, lot_id, area_id, space_no, space_type, status, x_coordinate, y_coordinate) VALUES
(1, 1, 1, 'A001', 'STANDARD', 'FREE', 10.00, 20.00),
(2, 1, 1, 'A002', 'CHARGING', 'OCCUPIED', 15.00, 20.00),
(3, 1, 1, 'A003', 'ACCESSIBLE', 'FREE', 20.00, 20.00),
(4, 1, 2, 'B001', 'STANDARD', 'FREE', 10.00, 40.00),
(5, 1, 2, 'B002', 'VIP', 'FAULT', 15.00, 40.00);

INSERT INTO device (id, lot_id, device_type, device_name, device_no, entrance_exit, ip, protocol, status, last_heartbeat_time) VALUES
(1, 1, 'GATE', '入口道闸1号', 'GATE-IN-001', 'IN', '192.168.1.101', 'TCP', 'ONLINE', NOW()),
(2, 1, 'GATE', '出口道闸1号', 'GATE-OUT-001', 'OUT', '192.168.1.102', 'TCP', 'ONLINE', NOW()),
(3, 1, 'CAMERA', '入口摄像机1号', 'CAM-IN-001', 'IN', '192.168.1.201', 'RTSP', 'ONLINE', NOW()),
(4, 1, 'CAMERA', '出口摄像机1号', 'CAM-OUT-001', 'OUT', '192.168.1.202', 'RTSP', 'OFFLINE', NULL),
(5, 1, 'SENSOR', '地磁A001', 'SEN-001', 'INNER', NULL, 'NB-IoT', 'ONLINE', NOW()),
(6, 1, 'GUIDE_SCREEN', '场外诱导屏1号', 'SCREEN-001', 'INNER', '192.168.1.301', 'HTTP', 'ONLINE', NOW());

UPDATE parking_space SET sensor_id = 5 WHERE id = 1;
UPDATE parking_space SET camera_id = 3 WHERE id = 1;

INSERT INTO fee_rule (id, lot_id, vehicle_category, rule_name, free_minutes, first_period_minutes, first_period_price, unit_period_minutes, unit_period_price, daily_cap, night_start, night_end, night_unit_price, status, remark) VALUES
(1, 1, 'TEMP', '中心广场临停标准费率', 30, 60, 5.00, 30, 2.00, 30.00, '22:00', '08:00', 1.00, 0, '示例计费规则');
