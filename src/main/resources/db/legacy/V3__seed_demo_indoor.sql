-- =====================================================================
-- V3 存量演示车场几何种子（由原客户端 MockParkingData 的生成规则一次性导出）
-- 用途：把两个车场的车位坐标、路网、设施、信标交还给后台，删除客户端内置几何
-- 说明：本脚本只写入「初始内容」，管理端可完整编辑/删除；重启服务不会重建
-- =====================================================================
USE parking_lot;

SET @rev = (SELECT current_rev FROM sync_rev_counter WHERE id = 1);
SET @rev = IFNULL(@rev, 0) + 1;
UPDATE sync_rev_counter SET current_rev = @rev WHERE id = 1;

-- ---------------------------------------------------------------- 高科大厦地上停车场
INSERT INTO parking_lot (lot_code, lot_name, address, longitude, latitude, business_hours, total_spaces, status, remark, rev, deleted)
SELECT 'gaoke', '高科大厦地上停车场', '武汉市洪山区佳园路 2 号（珞喻东路与佳园路交叉口）', 114.4274, 30.5085, '24 小时开放', 120, 0, '存量车场（种子数据）', @rev, 0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM parking_lot WHERE lot_code = 'gaoke');
UPDATE parking_lot SET price_description = '首小时 4 元，之后 2 元/小时，24 小时封顶 30 元', tags = '已接入室内导航|支持车位预约|充电车位',
  entrance_name = '佳园路入口', geo_fence_meters = 50, entry_floor_id = 'B1', nav_enabled = 1,
  total_spaces = 120, rev = @rev WHERE lot_code = 'gaoke';

DELETE b FROM beacon b JOIN parking_area a ON b.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id
WHERE l.lot_code = 'gaoke' AND b.uuid = 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AND b.minor < 1000;

-- gaoke B1
INSERT INTO parking_area (lot_id, area_name, area_code, floor_no, sort, remark, plan_width_px, plan_height_px, meters_per_px, entry_node_code, exit_node_code, nav_status, rev, deleted)
SELECT l.id, 'B1 层', 'B1', 'B1', 1, '室内导航楼层', 1932, 1080, 0.05, 'entry', 'exit', 'PUBLISHED', @rev, 0
FROM parking_lot l WHERE l.lot_code = 'gaoke'
  AND NOT EXISTS (SELECT 1 FROM parking_area a WHERE a.lot_id = l.id AND a.area_code = 'B1');
UPDATE parking_area a JOIN parking_lot l ON a.lot_id = l.id SET a.plan_width_px = 1932, a.plan_height_px = 1080, a.meters_per_px = 0.05, a.entry_node_code = 'entry', a.exit_node_code = 'exit', a.nav_status = 'PUBLISHED', a.rev = @rev WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1';

INSERT INTO parking_space (lot_id, area_id, space_no, space_type, status, x_coordinate, y_coordinate, width, height, near_elevator, position_desc, node_code, rev, deleted)
SELECT l.id, (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' LIMIT 1), v.space_no, v.space_type, 'FREE', v.x, v.y, v.w, v.h, v.near_elevator, v.position_desc, v.node_code, @rev, 0
FROM parking_lot l JOIN (
SELECT 'A01' AS space_no, 'STANDARD' AS space_type, 14 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_A01' AS node_code
UNION ALL SELECT 'A02' AS space_no, 'STANDARD' AS space_type, 19 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_A02' AS node_code
UNION ALL SELECT 'A03' AS space_no, 'STANDARD' AS space_type, 24 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_A03' AS node_code
UNION ALL SELECT 'A04' AS space_no, 'CHARGING' AS space_type, 29 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B1' AS position_desc, 'P_A04' AS node_code
UNION ALL SELECT 'A05' AS space_no, 'STANDARD' AS space_type, 34 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B1' AS position_desc, 'P_A05' AS node_code
UNION ALL SELECT 'A06' AS space_no, 'STANDARD' AS space_type, 39 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B1' AS position_desc, 'P_A06' AS node_code
UNION ALL SELECT 'A07' AS space_no, 'STANDARD' AS space_type, 44 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B1' AS position_desc, 'P_A07' AS node_code
UNION ALL SELECT 'A08' AS space_no, 'STANDARD' AS space_type, 49 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B1' AS position_desc, 'P_A08' AS node_code
UNION ALL SELECT 'A09' AS space_no, 'STANDARD' AS space_type, 54 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_A09' AS node_code
UNION ALL SELECT 'A10' AS space_no, 'STANDARD' AS space_type, 59 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_A10' AS node_code
UNION ALL SELECT 'A11' AS space_no, 'CHARGING' AS space_type, 64 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_A11' AS node_code
UNION ALL SELECT 'A12' AS space_no, 'STANDARD' AS space_type, 69 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_A12' AS node_code
UNION ALL SELECT 'A13' AS space_no, 'STANDARD' AS space_type, 74 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_A13' AS node_code
UNION ALL SELECT 'A14' AS space_no, 'STANDARD' AS space_type, 79 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_A14' AS node_code
UNION ALL SELECT 'A15' AS space_no, 'STANDARD' AS space_type, 84 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_A15' AS node_code
UNION ALL SELECT 'B01' AS space_no, 'CHARGING' AS space_type, 14 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_B01' AS node_code
UNION ALL SELECT 'B02' AS space_no, 'STANDARD' AS space_type, 19 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_B02' AS node_code
UNION ALL SELECT 'B03' AS space_no, 'STANDARD' AS space_type, 24 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_B03' AS node_code
UNION ALL SELECT 'B04' AS space_no, 'STANDARD' AS space_type, 29 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B2' AS position_desc, 'P_B04' AS node_code
UNION ALL SELECT 'B05' AS space_no, 'STANDARD' AS space_type, 34 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B2' AS position_desc, 'P_B05' AS node_code
UNION ALL SELECT 'B06' AS space_no, 'STANDARD' AS space_type, 39 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B2' AS position_desc, 'P_B06' AS node_code
UNION ALL SELECT 'B07' AS space_no, 'STANDARD' AS space_type, 44 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B2' AS position_desc, 'P_B07' AS node_code
UNION ALL SELECT 'B08' AS space_no, 'CHARGING' AS space_type, 49 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B2' AS position_desc, 'P_B08' AS node_code
UNION ALL SELECT 'B09' AS space_no, 'STANDARD' AS space_type, 54 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_B09' AS node_code
UNION ALL SELECT 'B10' AS space_no, 'STANDARD' AS space_type, 59 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_B10' AS node_code
UNION ALL SELECT 'B11' AS space_no, 'STANDARD' AS space_type, 64 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_B11' AS node_code
UNION ALL SELECT 'B12' AS space_no, 'STANDARD' AS space_type, 69 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_B12' AS node_code
UNION ALL SELECT 'B13' AS space_no, 'STANDARD' AS space_type, 74 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_B13' AS node_code
UNION ALL SELECT 'B14' AS space_no, 'STANDARD' AS space_type, 79 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_B14' AS node_code
UNION ALL SELECT 'B15' AS space_no, 'CHARGING' AS space_type, 84 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_B15' AS node_code
UNION ALL SELECT 'C01' AS space_no, 'STANDARD' AS space_type, 14 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_C01' AS node_code
UNION ALL SELECT 'C02' AS space_no, 'STANDARD' AS space_type, 19 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_C02' AS node_code
UNION ALL SELECT 'C03' AS space_no, 'STANDARD' AS space_type, 24 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_C03' AS node_code
UNION ALL SELECT 'C04' AS space_no, 'STANDARD' AS space_type, 29 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B3' AS position_desc, 'P_C04' AS node_code
UNION ALL SELECT 'C05' AS space_no, 'CHARGING' AS space_type, 34 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B3' AS position_desc, 'P_C05' AS node_code
UNION ALL SELECT 'C06' AS space_no, 'STANDARD' AS space_type, 39 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B3' AS position_desc, 'P_C06' AS node_code
UNION ALL SELECT 'C07' AS space_no, 'STANDARD' AS space_type, 44 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B3' AS position_desc, 'P_C07' AS node_code
UNION ALL SELECT 'C08' AS space_no, 'STANDARD' AS space_type, 49 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B3' AS position_desc, 'P_C08' AS node_code
UNION ALL SELECT 'C09' AS space_no, 'STANDARD' AS space_type, 54 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_C09' AS node_code
UNION ALL SELECT 'C10' AS space_no, 'STANDARD' AS space_type, 59 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_C10' AS node_code
UNION ALL SELECT 'C11' AS space_no, 'STANDARD' AS space_type, 64 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_C11' AS node_code
UNION ALL SELECT 'C12' AS space_no, 'CHARGING' AS space_type, 69 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_C12' AS node_code
UNION ALL SELECT 'C13' AS space_no, 'STANDARD' AS space_type, 74 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_C13' AS node_code
UNION ALL SELECT 'C14' AS space_no, 'STANDARD' AS space_type, 79 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_C14' AS node_code
UNION ALL SELECT 'C15' AS space_no, 'STANDARD' AS space_type, 84 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_C15' AS node_code
UNION ALL SELECT 'D01' AS space_no, 'STANDARD' AS space_type, 14 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_D01' AS node_code
UNION ALL SELECT 'D02' AS space_no, 'CHARGING' AS space_type, 19 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_D02' AS node_code
UNION ALL SELECT 'D03' AS space_no, 'STANDARD' AS space_type, 24 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_D03' AS node_code
UNION ALL SELECT 'D04' AS space_no, 'STANDARD' AS space_type, 29 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B4' AS position_desc, 'P_D04' AS node_code
UNION ALL SELECT 'D05' AS space_no, 'STANDARD' AS space_type, 34 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B4' AS position_desc, 'P_D05' AS node_code
UNION ALL SELECT 'D06' AS space_no, 'STANDARD' AS space_type, 39 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B4' AS position_desc, 'P_D06' AS node_code
UNION ALL SELECT 'D07' AS space_no, 'STANDARD' AS space_type, 44 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B4' AS position_desc, 'P_D07' AS node_code
UNION ALL SELECT 'D08' AS space_no, 'STANDARD' AS space_type, 49 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B4' AS position_desc, 'P_D08' AS node_code
UNION ALL SELECT 'D09' AS space_no, 'CHARGING' AS space_type, 54 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_D09' AS node_code
UNION ALL SELECT 'D10' AS space_no, 'STANDARD' AS space_type, 59 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_D10' AS node_code
UNION ALL SELECT 'D11' AS space_no, 'STANDARD' AS space_type, 64 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_D11' AS node_code
UNION ALL SELECT 'D12' AS space_no, 'STANDARD' AS space_type, 69 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_D12' AS node_code
UNION ALL SELECT 'D13' AS space_no, 'STANDARD' AS space_type, 74 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_D13' AS node_code
UNION ALL SELECT 'D14' AS space_no, 'STANDARD' AS space_type, 79 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_D14' AS node_code
UNION ALL SELECT 'D15' AS space_no, 'STANDARD' AS space_type, 84 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_D15' AS node_code
) v WHERE l.lot_code = 'gaoke'
ON DUPLICATE KEY UPDATE x_coordinate = VALUES(x_coordinate), y_coordinate = VALUES(y_coordinate), width = VALUES(width), height = VALUES(height), near_elevator = VALUES(near_elevator), position_desc = VALUES(position_desc), node_code = VALUES(node_code), rev = VALUES(rev);

INSERT INTO indoor_node (area_id, node_code, node_type, x, y, space_id, label, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' LIMIT 1), v.node_code, v.node_type, v.x, v.y, v.space_id, v.label, @rev, 0 FROM (
SELECT 'a1_left' AS node_code, 'CORRIDOR' AS node_type, 8 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_left' AS node_code, 'CORRIDOR' AS node_type, 8 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_right' AS node_code, 'CORRIDOR' AS node_type, 92.6 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_right' AS node_code, 'CORRIDOR' AS node_type, 92.6 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'entry' AS node_code, 'ENTRANCE' AS node_type, 1 AS x, 13 AS y, NULL AS space_id, '入口' AS label
UNION ALL SELECT 'exit' AS node_code, 'EXIT' AS node_type, 1 AS x, 39 AS y, NULL AS space_id, '出口' AS label
UNION ALL SELECT 'a1_0' AS node_code, 'CORRIDOR' AS node_type, 16.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_0' AS node_code, 'CORRIDOR' AS node_type, 16.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_1' AS node_code, 'CORRIDOR' AS node_type, 21.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_1' AS node_code, 'CORRIDOR' AS node_type, 21.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_2' AS node_code, 'CORRIDOR' AS node_type, 26.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_2' AS node_code, 'CORRIDOR' AS node_type, 26.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_3' AS node_code, 'CORRIDOR' AS node_type, 31.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_3' AS node_code, 'CORRIDOR' AS node_type, 31.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_4' AS node_code, 'CORRIDOR' AS node_type, 36.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_4' AS node_code, 'CORRIDOR' AS node_type, 36.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_5' AS node_code, 'CORRIDOR' AS node_type, 41.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_5' AS node_code, 'CORRIDOR' AS node_type, 41.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_6' AS node_code, 'CORRIDOR' AS node_type, 46.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_6' AS node_code, 'CORRIDOR' AS node_type, 46.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_7' AS node_code, 'CORRIDOR' AS node_type, 51.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_7' AS node_code, 'CORRIDOR' AS node_type, 51.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_8' AS node_code, 'CORRIDOR' AS node_type, 56.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_8' AS node_code, 'CORRIDOR' AS node_type, 56.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_9' AS node_code, 'CORRIDOR' AS node_type, 61.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_9' AS node_code, 'CORRIDOR' AS node_type, 61.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_10' AS node_code, 'CORRIDOR' AS node_type, 66.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_10' AS node_code, 'CORRIDOR' AS node_type, 66.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_11' AS node_code, 'CORRIDOR' AS node_type, 71.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_11' AS node_code, 'CORRIDOR' AS node_type, 71.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_12' AS node_code, 'CORRIDOR' AS node_type, 76.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_12' AS node_code, 'CORRIDOR' AS node_type, 76.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_13' AS node_code, 'CORRIDOR' AS node_type, 81.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_13' AS node_code, 'CORRIDOR' AS node_type, 81.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_14' AS node_code, 'CORRIDOR' AS node_type, 86.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_14' AS node_code, 'CORRIDOR' AS node_type, 86.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'P_A01' AS node_code, 'SPOT' AS node_type, 16.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'A01' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A02' AS node_code, 'SPOT' AS node_type, 21.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'A02' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A03' AS node_code, 'SPOT' AS node_type, 26.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'A03' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A04' AS node_code, 'SPOT' AS node_type, 31.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'A04' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A05' AS node_code, 'SPOT' AS node_type, 36.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'A05' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A06' AS node_code, 'SPOT' AS node_type, 41.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'A06' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A07' AS node_code, 'SPOT' AS node_type, 46.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'A07' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A08' AS node_code, 'SPOT' AS node_type, 51.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'A08' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A09' AS node_code, 'SPOT' AS node_type, 56.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'A09' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A10' AS node_code, 'SPOT' AS node_type, 61.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'A10' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A11' AS node_code, 'SPOT' AS node_type, 66.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'A11' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A12' AS node_code, 'SPOT' AS node_type, 71.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'A12' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A13' AS node_code, 'SPOT' AS node_type, 76.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'A13' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A14' AS node_code, 'SPOT' AS node_type, 81.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'A14' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A15' AS node_code, 'SPOT' AS node_type, 86.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'A15' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B01' AS node_code, 'SPOT' AS node_type, 16.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'B01' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B02' AS node_code, 'SPOT' AS node_type, 21.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'B02' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B03' AS node_code, 'SPOT' AS node_type, 26.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'B03' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B04' AS node_code, 'SPOT' AS node_type, 31.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'B04' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B05' AS node_code, 'SPOT' AS node_type, 36.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'B05' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B06' AS node_code, 'SPOT' AS node_type, 41.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'B06' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B07' AS node_code, 'SPOT' AS node_type, 46.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'B07' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B08' AS node_code, 'SPOT' AS node_type, 51.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'B08' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B09' AS node_code, 'SPOT' AS node_type, 56.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'B09' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B10' AS node_code, 'SPOT' AS node_type, 61.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'B10' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B11' AS node_code, 'SPOT' AS node_type, 66.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'B11' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B12' AS node_code, 'SPOT' AS node_type, 71.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'B12' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B13' AS node_code, 'SPOT' AS node_type, 76.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'B13' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B14' AS node_code, 'SPOT' AS node_type, 81.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'B14' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B15' AS node_code, 'SPOT' AS node_type, 86.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'B15' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C01' AS node_code, 'SPOT' AS node_type, 16.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'C01' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C02' AS node_code, 'SPOT' AS node_type, 21.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'C02' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C03' AS node_code, 'SPOT' AS node_type, 26.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'C03' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C04' AS node_code, 'SPOT' AS node_type, 31.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'C04' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C05' AS node_code, 'SPOT' AS node_type, 36.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'C05' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C06' AS node_code, 'SPOT' AS node_type, 41.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'C06' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C07' AS node_code, 'SPOT' AS node_type, 46.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'C07' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C08' AS node_code, 'SPOT' AS node_type, 51.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'C08' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C09' AS node_code, 'SPOT' AS node_type, 56.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'C09' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C10' AS node_code, 'SPOT' AS node_type, 61.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'C10' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C11' AS node_code, 'SPOT' AS node_type, 66.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'C11' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C12' AS node_code, 'SPOT' AS node_type, 71.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'C12' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C13' AS node_code, 'SPOT' AS node_type, 76.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'C13' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C14' AS node_code, 'SPOT' AS node_type, 81.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'C14' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C15' AS node_code, 'SPOT' AS node_type, 86.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'C15' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D01' AS node_code, 'SPOT' AS node_type, 16.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'D01' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D02' AS node_code, 'SPOT' AS node_type, 21.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'D02' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D03' AS node_code, 'SPOT' AS node_type, 26.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'D03' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D04' AS node_code, 'SPOT' AS node_type, 31.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'D04' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D05' AS node_code, 'SPOT' AS node_type, 36.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'D05' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D06' AS node_code, 'SPOT' AS node_type, 41.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'D06' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D07' AS node_code, 'SPOT' AS node_type, 46.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'D07' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D08' AS node_code, 'SPOT' AS node_type, 51.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'D08' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D09' AS node_code, 'SPOT' AS node_type, 56.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'D09' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D10' AS node_code, 'SPOT' AS node_type, 61.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'D10' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D11' AS node_code, 'SPOT' AS node_type, 66.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'D11' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D12' AS node_code, 'SPOT' AS node_type, 71.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'D12' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D13' AS node_code, 'SPOT' AS node_type, 76.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'D13' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D14' AS node_code, 'SPOT' AS node_type, 81.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'D14' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D15' AS node_code, 'SPOT' AS node_type, 86.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' AND s.space_no = 'D15' LIMIT 1) AS space_id, NULL AS label
) v
ON DUPLICATE KEY UPDATE node_type = VALUES(node_type), x = VALUES(x), y = VALUES(y), space_id = VALUES(space_id), label = VALUES(label), deleted = 0, rev = VALUES(rev);

INSERT IGNORE INTO indoor_edge (area_id, from_node_id, to_node_id, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' LIMIT 1), f.id, t.id, @rev, 0 FROM (
SELECT 'a1_left' AS from_code, 'a2_left' AS to_code
UNION ALL SELECT 'a1_right' AS from_code, 'a2_right' AS to_code
UNION ALL SELECT 'entry' AS from_code, 'a1_left' AS to_code
UNION ALL SELECT 'a2_left' AS from_code, 'exit' AS to_code
UNION ALL SELECT 'a1_left' AS from_code, 'a1_0' AS to_code
UNION ALL SELECT 'a1_14' AS from_code, 'a1_right' AS to_code
UNION ALL SELECT 'a2_right' AS from_code, 'a2_14' AS to_code
UNION ALL SELECT 'a2_0' AS from_code, 'a2_left' AS to_code
UNION ALL SELECT 'a1_0' AS from_code, 'a1_1' AS to_code
UNION ALL SELECT 'a2_1' AS from_code, 'a2_0' AS to_code
UNION ALL SELECT 'a1_1' AS from_code, 'a1_2' AS to_code
UNION ALL SELECT 'a2_2' AS from_code, 'a2_1' AS to_code
UNION ALL SELECT 'a1_2' AS from_code, 'a1_3' AS to_code
UNION ALL SELECT 'a2_3' AS from_code, 'a2_2' AS to_code
UNION ALL SELECT 'a1_3' AS from_code, 'a1_4' AS to_code
UNION ALL SELECT 'a2_4' AS from_code, 'a2_3' AS to_code
UNION ALL SELECT 'a1_4' AS from_code, 'a1_5' AS to_code
UNION ALL SELECT 'a2_5' AS from_code, 'a2_4' AS to_code
UNION ALL SELECT 'a1_5' AS from_code, 'a1_6' AS to_code
UNION ALL SELECT 'a2_6' AS from_code, 'a2_5' AS to_code
UNION ALL SELECT 'a1_6' AS from_code, 'a1_7' AS to_code
UNION ALL SELECT 'a2_7' AS from_code, 'a2_6' AS to_code
UNION ALL SELECT 'a1_7' AS from_code, 'a1_8' AS to_code
UNION ALL SELECT 'a2_8' AS from_code, 'a2_7' AS to_code
UNION ALL SELECT 'a1_8' AS from_code, 'a1_9' AS to_code
UNION ALL SELECT 'a2_9' AS from_code, 'a2_8' AS to_code
UNION ALL SELECT 'a1_9' AS from_code, 'a1_10' AS to_code
UNION ALL SELECT 'a2_10' AS from_code, 'a2_9' AS to_code
UNION ALL SELECT 'a1_10' AS from_code, 'a1_11' AS to_code
UNION ALL SELECT 'a2_11' AS from_code, 'a2_10' AS to_code
UNION ALL SELECT 'a1_11' AS from_code, 'a1_12' AS to_code
UNION ALL SELECT 'a2_12' AS from_code, 'a2_11' AS to_code
UNION ALL SELECT 'a1_12' AS from_code, 'a1_13' AS to_code
UNION ALL SELECT 'a2_13' AS from_code, 'a2_12' AS to_code
UNION ALL SELECT 'a1_13' AS from_code, 'a1_14' AS to_code
UNION ALL SELECT 'a2_14' AS from_code, 'a2_13' AS to_code
UNION ALL SELECT 'P_A01' AS from_code, 'a1_0' AS to_code
UNION ALL SELECT 'a1_0' AS from_code, 'P_A01' AS to_code
UNION ALL SELECT 'P_A02' AS from_code, 'a1_1' AS to_code
UNION ALL SELECT 'a1_1' AS from_code, 'P_A02' AS to_code
UNION ALL SELECT 'P_A03' AS from_code, 'a1_2' AS to_code
UNION ALL SELECT 'a1_2' AS from_code, 'P_A03' AS to_code
UNION ALL SELECT 'P_A04' AS from_code, 'a1_3' AS to_code
UNION ALL SELECT 'a1_3' AS from_code, 'P_A04' AS to_code
UNION ALL SELECT 'P_A05' AS from_code, 'a1_4' AS to_code
UNION ALL SELECT 'a1_4' AS from_code, 'P_A05' AS to_code
UNION ALL SELECT 'P_A06' AS from_code, 'a1_5' AS to_code
UNION ALL SELECT 'a1_5' AS from_code, 'P_A06' AS to_code
UNION ALL SELECT 'P_A07' AS from_code, 'a1_6' AS to_code
UNION ALL SELECT 'a1_6' AS from_code, 'P_A07' AS to_code
UNION ALL SELECT 'P_A08' AS from_code, 'a1_7' AS to_code
UNION ALL SELECT 'a1_7' AS from_code, 'P_A08' AS to_code
UNION ALL SELECT 'P_A09' AS from_code, 'a1_8' AS to_code
UNION ALL SELECT 'a1_8' AS from_code, 'P_A09' AS to_code
UNION ALL SELECT 'P_A10' AS from_code, 'a1_9' AS to_code
UNION ALL SELECT 'a1_9' AS from_code, 'P_A10' AS to_code
UNION ALL SELECT 'P_A11' AS from_code, 'a1_10' AS to_code
UNION ALL SELECT 'a1_10' AS from_code, 'P_A11' AS to_code
UNION ALL SELECT 'P_A12' AS from_code, 'a1_11' AS to_code
UNION ALL SELECT 'a1_11' AS from_code, 'P_A12' AS to_code
UNION ALL SELECT 'P_A13' AS from_code, 'a1_12' AS to_code
UNION ALL SELECT 'a1_12' AS from_code, 'P_A13' AS to_code
UNION ALL SELECT 'P_A14' AS from_code, 'a1_13' AS to_code
UNION ALL SELECT 'a1_13' AS from_code, 'P_A14' AS to_code
UNION ALL SELECT 'P_A15' AS from_code, 'a1_14' AS to_code
UNION ALL SELECT 'a1_14' AS from_code, 'P_A15' AS to_code
UNION ALL SELECT 'P_B01' AS from_code, 'a1_0' AS to_code
UNION ALL SELECT 'a1_0' AS from_code, 'P_B01' AS to_code
UNION ALL SELECT 'P_B02' AS from_code, 'a1_1' AS to_code
UNION ALL SELECT 'a1_1' AS from_code, 'P_B02' AS to_code
UNION ALL SELECT 'P_B03' AS from_code, 'a1_2' AS to_code
UNION ALL SELECT 'a1_2' AS from_code, 'P_B03' AS to_code
UNION ALL SELECT 'P_B04' AS from_code, 'a1_3' AS to_code
UNION ALL SELECT 'a1_3' AS from_code, 'P_B04' AS to_code
UNION ALL SELECT 'P_B05' AS from_code, 'a1_4' AS to_code
UNION ALL SELECT 'a1_4' AS from_code, 'P_B05' AS to_code
UNION ALL SELECT 'P_B06' AS from_code, 'a1_5' AS to_code
UNION ALL SELECT 'a1_5' AS from_code, 'P_B06' AS to_code
UNION ALL SELECT 'P_B07' AS from_code, 'a1_6' AS to_code
UNION ALL SELECT 'a1_6' AS from_code, 'P_B07' AS to_code
UNION ALL SELECT 'P_B08' AS from_code, 'a1_7' AS to_code
UNION ALL SELECT 'a1_7' AS from_code, 'P_B08' AS to_code
UNION ALL SELECT 'P_B09' AS from_code, 'a1_8' AS to_code
UNION ALL SELECT 'a1_8' AS from_code, 'P_B09' AS to_code
UNION ALL SELECT 'P_B10' AS from_code, 'a1_9' AS to_code
UNION ALL SELECT 'a1_9' AS from_code, 'P_B10' AS to_code
UNION ALL SELECT 'P_B11' AS from_code, 'a1_10' AS to_code
UNION ALL SELECT 'a1_10' AS from_code, 'P_B11' AS to_code
UNION ALL SELECT 'P_B12' AS from_code, 'a1_11' AS to_code
UNION ALL SELECT 'a1_11' AS from_code, 'P_B12' AS to_code
UNION ALL SELECT 'P_B13' AS from_code, 'a1_12' AS to_code
UNION ALL SELECT 'a1_12' AS from_code, 'P_B13' AS to_code
UNION ALL SELECT 'P_B14' AS from_code, 'a1_13' AS to_code
UNION ALL SELECT 'a1_13' AS from_code, 'P_B14' AS to_code
UNION ALL SELECT 'P_B15' AS from_code, 'a1_14' AS to_code
UNION ALL SELECT 'a1_14' AS from_code, 'P_B15' AS to_code
UNION ALL SELECT 'P_C01' AS from_code, 'a2_0' AS to_code
UNION ALL SELECT 'a2_0' AS from_code, 'P_C01' AS to_code
UNION ALL SELECT 'P_C02' AS from_code, 'a2_1' AS to_code
UNION ALL SELECT 'a2_1' AS from_code, 'P_C02' AS to_code
UNION ALL SELECT 'P_C03' AS from_code, 'a2_2' AS to_code
UNION ALL SELECT 'a2_2' AS from_code, 'P_C03' AS to_code
UNION ALL SELECT 'P_C04' AS from_code, 'a2_3' AS to_code
UNION ALL SELECT 'a2_3' AS from_code, 'P_C04' AS to_code
UNION ALL SELECT 'P_C05' AS from_code, 'a2_4' AS to_code
UNION ALL SELECT 'a2_4' AS from_code, 'P_C05' AS to_code
UNION ALL SELECT 'P_C06' AS from_code, 'a2_5' AS to_code
UNION ALL SELECT 'a2_5' AS from_code, 'P_C06' AS to_code
UNION ALL SELECT 'P_C07' AS from_code, 'a2_6' AS to_code
UNION ALL SELECT 'a2_6' AS from_code, 'P_C07' AS to_code
UNION ALL SELECT 'P_C08' AS from_code, 'a2_7' AS to_code
UNION ALL SELECT 'a2_7' AS from_code, 'P_C08' AS to_code
UNION ALL SELECT 'P_C09' AS from_code, 'a2_8' AS to_code
UNION ALL SELECT 'a2_8' AS from_code, 'P_C09' AS to_code
UNION ALL SELECT 'P_C10' AS from_code, 'a2_9' AS to_code
UNION ALL SELECT 'a2_9' AS from_code, 'P_C10' AS to_code
UNION ALL SELECT 'P_C11' AS from_code, 'a2_10' AS to_code
UNION ALL SELECT 'a2_10' AS from_code, 'P_C11' AS to_code
UNION ALL SELECT 'P_C12' AS from_code, 'a2_11' AS to_code
UNION ALL SELECT 'a2_11' AS from_code, 'P_C12' AS to_code
UNION ALL SELECT 'P_C13' AS from_code, 'a2_12' AS to_code
UNION ALL SELECT 'a2_12' AS from_code, 'P_C13' AS to_code
UNION ALL SELECT 'P_C14' AS from_code, 'a2_13' AS to_code
UNION ALL SELECT 'a2_13' AS from_code, 'P_C14' AS to_code
UNION ALL SELECT 'P_C15' AS from_code, 'a2_14' AS to_code
UNION ALL SELECT 'a2_14' AS from_code, 'P_C15' AS to_code
UNION ALL SELECT 'P_D01' AS from_code, 'a2_0' AS to_code
UNION ALL SELECT 'a2_0' AS from_code, 'P_D01' AS to_code
UNION ALL SELECT 'P_D02' AS from_code, 'a2_1' AS to_code
UNION ALL SELECT 'a2_1' AS from_code, 'P_D02' AS to_code
UNION ALL SELECT 'P_D03' AS from_code, 'a2_2' AS to_code
UNION ALL SELECT 'a2_2' AS from_code, 'P_D03' AS to_code
UNION ALL SELECT 'P_D04' AS from_code, 'a2_3' AS to_code
UNION ALL SELECT 'a2_3' AS from_code, 'P_D04' AS to_code
UNION ALL SELECT 'P_D05' AS from_code, 'a2_4' AS to_code
UNION ALL SELECT 'a2_4' AS from_code, 'P_D05' AS to_code
UNION ALL SELECT 'P_D06' AS from_code, 'a2_5' AS to_code
UNION ALL SELECT 'a2_5' AS from_code, 'P_D06' AS to_code
UNION ALL SELECT 'P_D07' AS from_code, 'a2_6' AS to_code
UNION ALL SELECT 'a2_6' AS from_code, 'P_D07' AS to_code
UNION ALL SELECT 'P_D08' AS from_code, 'a2_7' AS to_code
UNION ALL SELECT 'a2_7' AS from_code, 'P_D08' AS to_code
UNION ALL SELECT 'P_D09' AS from_code, 'a2_8' AS to_code
UNION ALL SELECT 'a2_8' AS from_code, 'P_D09' AS to_code
UNION ALL SELECT 'P_D10' AS from_code, 'a2_9' AS to_code
UNION ALL SELECT 'a2_9' AS from_code, 'P_D10' AS to_code
UNION ALL SELECT 'P_D11' AS from_code, 'a2_10' AS to_code
UNION ALL SELECT 'a2_10' AS from_code, 'P_D11' AS to_code
UNION ALL SELECT 'P_D12' AS from_code, 'a2_11' AS to_code
UNION ALL SELECT 'a2_11' AS from_code, 'P_D12' AS to_code
UNION ALL SELECT 'P_D13' AS from_code, 'a2_12' AS to_code
UNION ALL SELECT 'a2_12' AS from_code, 'P_D13' AS to_code
UNION ALL SELECT 'P_D14' AS from_code, 'a2_13' AS to_code
UNION ALL SELECT 'a2_13' AS from_code, 'P_D14' AS to_code
UNION ALL SELECT 'P_D15' AS from_code, 'a2_14' AS to_code
UNION ALL SELECT 'a2_14' AS from_code, 'P_D15' AS to_code
) v JOIN indoor_node f ON f.area_id = (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' LIMIT 1) AND f.node_code = v.from_code
JOIN indoor_node t ON t.area_id = (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' LIMIT 1) AND t.node_code = v.to_code;

INSERT INTO indoor_landmark (area_id, type, x, y, width, height, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' LIMIT 1), 'PILLAR', v.x, v.y, v.w, v.h, @rev, 0 FROM (
SELECT 20 AS x, 26 AS y, 1.6 AS w, 1.6 AS h
UNION ALL SELECT 34 AS x, 26 AS y, 1.6 AS w, 1.6 AS h
UNION ALL SELECT 48 AS x, 26 AS y, 1.6 AS w, 1.6 AS h
UNION ALL SELECT 16 AS x, 1.2 AS y, 1.2 AS w, 1.2 AS h
UNION ALL SELECT 86.6 AS x, 1.2 AS y, 1.2 AS w, 1.2 AS h
) v WHERE NOT EXISTS (SELECT 1 FROM indoor_landmark where area_id = (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' LIMIT 1) AND type = 'PILLAR');

INSERT INTO indoor_landmark (area_id, type, x, y, label, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' LIMIT 1), v.type, v.x, v.y, v.label, @rev, 0 FROM (
SELECT 'ENTRANCE' AS type, 1 AS x, 13 AS y, '入口' AS label
UNION ALL SELECT 'EXIT' AS type, 1 AS x, 39 AS y, '出口' AS label
UNION ALL SELECT 'ELEVATOR' AS type, 68.91 AS x, 26 AS y, '电梯厅' AS label
UNION ALL SELECT 'STAIRS' AS type, 46.91 AS x, 26 AS y, '楼梯' AS label
) v WHERE NOT EXISTS (SELECT 1 FROM indoor_landmark where area_id = (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' LIMIT 1) AND type IN ('ENTRANCE','EXIT','ELEVATOR','STAIRS'));

INSERT INTO beacon (area_id, uuid, major, minor, x, y, tx_power, status, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B1' LIMIT 1), v.uuid, v.major, v.minor, v.x, v.y, -59, 'ACTIVE', @rev, 0 FROM (
SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1000 AS minor, 6 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1001 AS minor, 18 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1002 AS minor, 30 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1003 AS minor, 42 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1004 AS minor, 54 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1005 AS minor, 66 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1006 AS minor, 78 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1007 AS minor, 90 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1008 AS minor, 6 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1009 AS minor, 18 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1010 AS minor, 30 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1011 AS minor, 42 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1012 AS minor, 54 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1013 AS minor, 66 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1014 AS minor, 78 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1015 AS minor, 90 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1016 AS minor, 6 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1017 AS minor, 18 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1018 AS minor, 30 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1019 AS minor, 42 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1020 AS minor, 54 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1021 AS minor, 66 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1022 AS minor, 78 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1023 AS minor, 90 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1024 AS minor, 6 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1025 AS minor, 18 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1026 AS minor, 30 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1027 AS minor, 42 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1028 AS minor, 54 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1029 AS minor, 66 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1030 AS minor, 78 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 1031 AS minor, 90 AS x, 42 AS y
) v
ON DUPLICATE KEY UPDATE area_id = VALUES(area_id), x = VALUES(x), y = VALUES(y), deleted = 0, rev = VALUES(rev);

-- gaoke B2
INSERT INTO parking_area (lot_id, area_name, area_code, floor_no, sort, remark, plan_width_px, plan_height_px, meters_per_px, entry_node_code, exit_node_code, nav_status, rev, deleted)
SELECT l.id, 'B2 层', 'B2', 'B2', 2, '室内导航楼层', 1932, 1080, 0.05, 'entry', 'exit', 'PUBLISHED', @rev, 0
FROM parking_lot l WHERE l.lot_code = 'gaoke'
  AND NOT EXISTS (SELECT 1 FROM parking_area a WHERE a.lot_id = l.id AND a.area_code = 'B2');
UPDATE parking_area a JOIN parking_lot l ON a.lot_id = l.id SET a.plan_width_px = 1932, a.plan_height_px = 1080, a.meters_per_px = 0.05, a.entry_node_code = 'entry', a.exit_node_code = 'exit', a.nav_status = 'PUBLISHED', a.rev = @rev WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2';

INSERT INTO parking_space (lot_id, area_id, space_no, space_type, status, x_coordinate, y_coordinate, width, height, near_elevator, position_desc, node_code, rev, deleted)
SELECT l.id, (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' LIMIT 1), v.space_no, v.space_type, 'FREE', v.x, v.y, v.w, v.h, v.near_elevator, v.position_desc, v.node_code, @rev, 0
FROM parking_lot l JOIN (
SELECT 'A01' AS space_no, 'STANDARD' AS space_type, 14 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_A01' AS node_code
UNION ALL SELECT 'A02' AS space_no, 'STANDARD' AS space_type, 19 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_A02' AS node_code
UNION ALL SELECT 'A03' AS space_no, 'STANDARD' AS space_type, 24 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_A03' AS node_code
UNION ALL SELECT 'A04' AS space_no, 'STANDARD' AS space_type, 29 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_A04' AS node_code
UNION ALL SELECT 'A05' AS space_no, 'STANDARD' AS space_type, 34 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_A05' AS node_code
UNION ALL SELECT 'A06' AS space_no, 'CHARGING' AS space_type, 39 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_A06' AS node_code
UNION ALL SELECT 'A07' AS space_no, 'STANDARD' AS space_type, 44 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_A07' AS node_code
UNION ALL SELECT 'A08' AS space_no, 'STANDARD' AS space_type, 49 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_A08' AS node_code
UNION ALL SELECT 'A09' AS space_no, 'STANDARD' AS space_type, 54 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B1' AS position_desc, 'P_A09' AS node_code
UNION ALL SELECT 'A10' AS space_no, 'STANDARD' AS space_type, 59 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B1' AS position_desc, 'P_A10' AS node_code
UNION ALL SELECT 'A11' AS space_no, 'STANDARD' AS space_type, 64 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B1' AS position_desc, 'P_A11' AS node_code
UNION ALL SELECT 'A12' AS space_no, 'STANDARD' AS space_type, 69 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B1' AS position_desc, 'P_A12' AS node_code
UNION ALL SELECT 'A13' AS space_no, 'CHARGING' AS space_type, 74 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_A13' AS node_code
UNION ALL SELECT 'A14' AS space_no, 'STANDARD' AS space_type, 79 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_A14' AS node_code
UNION ALL SELECT 'A15' AS space_no, 'STANDARD' AS space_type, 84 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_A15' AS node_code
UNION ALL SELECT 'B01' AS space_no, 'STANDARD' AS space_type, 14 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_B01' AS node_code
UNION ALL SELECT 'B02' AS space_no, 'STANDARD' AS space_type, 19 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_B02' AS node_code
UNION ALL SELECT 'B03' AS space_no, 'CHARGING' AS space_type, 24 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_B03' AS node_code
UNION ALL SELECT 'B04' AS space_no, 'STANDARD' AS space_type, 29 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_B04' AS node_code
UNION ALL SELECT 'B05' AS space_no, 'STANDARD' AS space_type, 34 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_B05' AS node_code
UNION ALL SELECT 'B06' AS space_no, 'STANDARD' AS space_type, 39 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_B06' AS node_code
UNION ALL SELECT 'B07' AS space_no, 'STANDARD' AS space_type, 44 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_B07' AS node_code
UNION ALL SELECT 'B08' AS space_no, 'STANDARD' AS space_type, 49 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_B08' AS node_code
UNION ALL SELECT 'B09' AS space_no, 'STANDARD' AS space_type, 54 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B2' AS position_desc, 'P_B09' AS node_code
UNION ALL SELECT 'B10' AS space_no, 'CHARGING' AS space_type, 59 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B2' AS position_desc, 'P_B10' AS node_code
UNION ALL SELECT 'B11' AS space_no, 'STANDARD' AS space_type, 64 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B2' AS position_desc, 'P_B11' AS node_code
UNION ALL SELECT 'B12' AS space_no, 'STANDARD' AS space_type, 69 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B2' AS position_desc, 'P_B12' AS node_code
UNION ALL SELECT 'B13' AS space_no, 'STANDARD' AS space_type, 74 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_B13' AS node_code
UNION ALL SELECT 'B14' AS space_no, 'STANDARD' AS space_type, 79 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_B14' AS node_code
UNION ALL SELECT 'B15' AS space_no, 'STANDARD' AS space_type, 84 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_B15' AS node_code
UNION ALL SELECT 'C01' AS space_no, 'STANDARD' AS space_type, 14 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_C01' AS node_code
UNION ALL SELECT 'C02' AS space_no, 'STANDARD' AS space_type, 19 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_C02' AS node_code
UNION ALL SELECT 'C03' AS space_no, 'STANDARD' AS space_type, 24 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_C03' AS node_code
UNION ALL SELECT 'C04' AS space_no, 'STANDARD' AS space_type, 29 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_C04' AS node_code
UNION ALL SELECT 'C05' AS space_no, 'STANDARD' AS space_type, 34 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_C05' AS node_code
UNION ALL SELECT 'C06' AS space_no, 'STANDARD' AS space_type, 39 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_C06' AS node_code
UNION ALL SELECT 'C07' AS space_no, 'CHARGING' AS space_type, 44 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_C07' AS node_code
UNION ALL SELECT 'C08' AS space_no, 'STANDARD' AS space_type, 49 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_C08' AS node_code
UNION ALL SELECT 'C09' AS space_no, 'STANDARD' AS space_type, 54 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B3' AS position_desc, 'P_C09' AS node_code
UNION ALL SELECT 'C10' AS space_no, 'STANDARD' AS space_type, 59 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B3' AS position_desc, 'P_C10' AS node_code
UNION ALL SELECT 'C11' AS space_no, 'STANDARD' AS space_type, 64 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B3' AS position_desc, 'P_C11' AS node_code
UNION ALL SELECT 'C12' AS space_no, 'STANDARD' AS space_type, 69 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B3' AS position_desc, 'P_C12' AS node_code
UNION ALL SELECT 'C13' AS space_no, 'STANDARD' AS space_type, 74 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_C13' AS node_code
UNION ALL SELECT 'C14' AS space_no, 'CHARGING' AS space_type, 79 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_C14' AS node_code
UNION ALL SELECT 'C15' AS space_no, 'STANDARD' AS space_type, 84 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_C15' AS node_code
UNION ALL SELECT 'D01' AS space_no, 'STANDARD' AS space_type, 14 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_D01' AS node_code
UNION ALL SELECT 'D02' AS space_no, 'STANDARD' AS space_type, 19 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_D02' AS node_code
UNION ALL SELECT 'D03' AS space_no, 'STANDARD' AS space_type, 24 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_D03' AS node_code
UNION ALL SELECT 'D04' AS space_no, 'CHARGING' AS space_type, 29 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_D04' AS node_code
UNION ALL SELECT 'D05' AS space_no, 'STANDARD' AS space_type, 34 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_D05' AS node_code
UNION ALL SELECT 'D06' AS space_no, 'STANDARD' AS space_type, 39 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_D06' AS node_code
UNION ALL SELECT 'D07' AS space_no, 'STANDARD' AS space_type, 44 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_D07' AS node_code
UNION ALL SELECT 'D08' AS space_no, 'STANDARD' AS space_type, 49 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_D08' AS node_code
UNION ALL SELECT 'D09' AS space_no, 'STANDARD' AS space_type, 54 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B4' AS position_desc, 'P_D09' AS node_code
UNION ALL SELECT 'D10' AS space_no, 'STANDARD' AS space_type, 59 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B4' AS position_desc, 'P_D10' AS node_code
UNION ALL SELECT 'D11' AS space_no, 'CHARGING' AS space_type, 64 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B4' AS position_desc, 'P_D11' AS node_code
UNION ALL SELECT 'D12' AS space_no, 'STANDARD' AS space_type, 69 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B4' AS position_desc, 'P_D12' AS node_code
UNION ALL SELECT 'D13' AS space_no, 'STANDARD' AS space_type, 74 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_D13' AS node_code
UNION ALL SELECT 'D14' AS space_no, 'STANDARD' AS space_type, 79 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_D14' AS node_code
UNION ALL SELECT 'D15' AS space_no, 'STANDARD' AS space_type, 84 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_D15' AS node_code
) v WHERE l.lot_code = 'gaoke'
ON DUPLICATE KEY UPDATE x_coordinate = VALUES(x_coordinate), y_coordinate = VALUES(y_coordinate), width = VALUES(width), height = VALUES(height), near_elevator = VALUES(near_elevator), position_desc = VALUES(position_desc), node_code = VALUES(node_code), rev = VALUES(rev);

INSERT INTO indoor_node (area_id, node_code, node_type, x, y, space_id, label, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' LIMIT 1), v.node_code, v.node_type, v.x, v.y, v.space_id, v.label, @rev, 0 FROM (
SELECT 'a1_left' AS node_code, 'CORRIDOR' AS node_type, 8 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_left' AS node_code, 'CORRIDOR' AS node_type, 8 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_right' AS node_code, 'CORRIDOR' AS node_type, 92.6 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_right' AS node_code, 'CORRIDOR' AS node_type, 92.6 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'entry' AS node_code, 'ENTRANCE' AS node_type, 1 AS x, 13 AS y, NULL AS space_id, '入口' AS label
UNION ALL SELECT 'exit' AS node_code, 'EXIT' AS node_type, 1 AS x, 39 AS y, NULL AS space_id, '出口' AS label
UNION ALL SELECT 'a1_0' AS node_code, 'CORRIDOR' AS node_type, 16.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_0' AS node_code, 'CORRIDOR' AS node_type, 16.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_1' AS node_code, 'CORRIDOR' AS node_type, 21.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_1' AS node_code, 'CORRIDOR' AS node_type, 21.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_2' AS node_code, 'CORRIDOR' AS node_type, 26.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_2' AS node_code, 'CORRIDOR' AS node_type, 26.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_3' AS node_code, 'CORRIDOR' AS node_type, 31.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_3' AS node_code, 'CORRIDOR' AS node_type, 31.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_4' AS node_code, 'CORRIDOR' AS node_type, 36.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_4' AS node_code, 'CORRIDOR' AS node_type, 36.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_5' AS node_code, 'CORRIDOR' AS node_type, 41.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_5' AS node_code, 'CORRIDOR' AS node_type, 41.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_6' AS node_code, 'CORRIDOR' AS node_type, 46.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_6' AS node_code, 'CORRIDOR' AS node_type, 46.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_7' AS node_code, 'CORRIDOR' AS node_type, 51.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_7' AS node_code, 'CORRIDOR' AS node_type, 51.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_8' AS node_code, 'CORRIDOR' AS node_type, 56.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_8' AS node_code, 'CORRIDOR' AS node_type, 56.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_9' AS node_code, 'CORRIDOR' AS node_type, 61.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_9' AS node_code, 'CORRIDOR' AS node_type, 61.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_10' AS node_code, 'CORRIDOR' AS node_type, 66.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_10' AS node_code, 'CORRIDOR' AS node_type, 66.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_11' AS node_code, 'CORRIDOR' AS node_type, 71.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_11' AS node_code, 'CORRIDOR' AS node_type, 71.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_12' AS node_code, 'CORRIDOR' AS node_type, 76.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_12' AS node_code, 'CORRIDOR' AS node_type, 76.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_13' AS node_code, 'CORRIDOR' AS node_type, 81.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_13' AS node_code, 'CORRIDOR' AS node_type, 81.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_14' AS node_code, 'CORRIDOR' AS node_type, 86.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_14' AS node_code, 'CORRIDOR' AS node_type, 86.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'P_A01' AS node_code, 'SPOT' AS node_type, 16.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'A01' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A02' AS node_code, 'SPOT' AS node_type, 21.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'A02' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A03' AS node_code, 'SPOT' AS node_type, 26.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'A03' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A04' AS node_code, 'SPOT' AS node_type, 31.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'A04' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A05' AS node_code, 'SPOT' AS node_type, 36.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'A05' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A06' AS node_code, 'SPOT' AS node_type, 41.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'A06' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A07' AS node_code, 'SPOT' AS node_type, 46.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'A07' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A08' AS node_code, 'SPOT' AS node_type, 51.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'A08' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A09' AS node_code, 'SPOT' AS node_type, 56.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'A09' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A10' AS node_code, 'SPOT' AS node_type, 61.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'A10' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A11' AS node_code, 'SPOT' AS node_type, 66.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'A11' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A12' AS node_code, 'SPOT' AS node_type, 71.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'A12' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A13' AS node_code, 'SPOT' AS node_type, 76.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'A13' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A14' AS node_code, 'SPOT' AS node_type, 81.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'A14' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A15' AS node_code, 'SPOT' AS node_type, 86.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'A15' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B01' AS node_code, 'SPOT' AS node_type, 16.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'B01' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B02' AS node_code, 'SPOT' AS node_type, 21.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'B02' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B03' AS node_code, 'SPOT' AS node_type, 26.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'B03' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B04' AS node_code, 'SPOT' AS node_type, 31.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'B04' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B05' AS node_code, 'SPOT' AS node_type, 36.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'B05' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B06' AS node_code, 'SPOT' AS node_type, 41.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'B06' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B07' AS node_code, 'SPOT' AS node_type, 46.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'B07' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B08' AS node_code, 'SPOT' AS node_type, 51.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'B08' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B09' AS node_code, 'SPOT' AS node_type, 56.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'B09' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B10' AS node_code, 'SPOT' AS node_type, 61.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'B10' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B11' AS node_code, 'SPOT' AS node_type, 66.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'B11' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B12' AS node_code, 'SPOT' AS node_type, 71.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'B12' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B13' AS node_code, 'SPOT' AS node_type, 76.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'B13' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B14' AS node_code, 'SPOT' AS node_type, 81.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'B14' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B15' AS node_code, 'SPOT' AS node_type, 86.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'B15' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C01' AS node_code, 'SPOT' AS node_type, 16.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'C01' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C02' AS node_code, 'SPOT' AS node_type, 21.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'C02' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C03' AS node_code, 'SPOT' AS node_type, 26.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'C03' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C04' AS node_code, 'SPOT' AS node_type, 31.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'C04' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C05' AS node_code, 'SPOT' AS node_type, 36.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'C05' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C06' AS node_code, 'SPOT' AS node_type, 41.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'C06' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C07' AS node_code, 'SPOT' AS node_type, 46.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'C07' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C08' AS node_code, 'SPOT' AS node_type, 51.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'C08' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C09' AS node_code, 'SPOT' AS node_type, 56.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'C09' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C10' AS node_code, 'SPOT' AS node_type, 61.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'C10' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C11' AS node_code, 'SPOT' AS node_type, 66.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'C11' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C12' AS node_code, 'SPOT' AS node_type, 71.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'C12' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C13' AS node_code, 'SPOT' AS node_type, 76.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'C13' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C14' AS node_code, 'SPOT' AS node_type, 81.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'C14' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C15' AS node_code, 'SPOT' AS node_type, 86.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'C15' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D01' AS node_code, 'SPOT' AS node_type, 16.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'D01' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D02' AS node_code, 'SPOT' AS node_type, 21.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'D02' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D03' AS node_code, 'SPOT' AS node_type, 26.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'D03' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D04' AS node_code, 'SPOT' AS node_type, 31.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'D04' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D05' AS node_code, 'SPOT' AS node_type, 36.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'D05' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D06' AS node_code, 'SPOT' AS node_type, 41.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'D06' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D07' AS node_code, 'SPOT' AS node_type, 46.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'D07' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D08' AS node_code, 'SPOT' AS node_type, 51.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'D08' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D09' AS node_code, 'SPOT' AS node_type, 56.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'D09' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D10' AS node_code, 'SPOT' AS node_type, 61.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'D10' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D11' AS node_code, 'SPOT' AS node_type, 66.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'D11' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D12' AS node_code, 'SPOT' AS node_type, 71.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'D12' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D13' AS node_code, 'SPOT' AS node_type, 76.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'D13' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D14' AS node_code, 'SPOT' AS node_type, 81.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'D14' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D15' AS node_code, 'SPOT' AS node_type, 86.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' AND s.space_no = 'D15' LIMIT 1) AS space_id, NULL AS label
) v
ON DUPLICATE KEY UPDATE node_type = VALUES(node_type), x = VALUES(x), y = VALUES(y), space_id = VALUES(space_id), label = VALUES(label), deleted = 0, rev = VALUES(rev);

INSERT IGNORE INTO indoor_edge (area_id, from_node_id, to_node_id, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' LIMIT 1), f.id, t.id, @rev, 0 FROM (
SELECT 'a1_left' AS from_code, 'a2_left' AS to_code
UNION ALL SELECT 'a1_right' AS from_code, 'a2_right' AS to_code
UNION ALL SELECT 'entry' AS from_code, 'a1_left' AS to_code
UNION ALL SELECT 'a2_left' AS from_code, 'exit' AS to_code
UNION ALL SELECT 'a1_left' AS from_code, 'a1_0' AS to_code
UNION ALL SELECT 'a1_14' AS from_code, 'a1_right' AS to_code
UNION ALL SELECT 'a2_right' AS from_code, 'a2_14' AS to_code
UNION ALL SELECT 'a2_0' AS from_code, 'a2_left' AS to_code
UNION ALL SELECT 'a1_0' AS from_code, 'a1_1' AS to_code
UNION ALL SELECT 'a2_1' AS from_code, 'a2_0' AS to_code
UNION ALL SELECT 'a1_1' AS from_code, 'a1_2' AS to_code
UNION ALL SELECT 'a2_2' AS from_code, 'a2_1' AS to_code
UNION ALL SELECT 'a1_2' AS from_code, 'a1_3' AS to_code
UNION ALL SELECT 'a2_3' AS from_code, 'a2_2' AS to_code
UNION ALL SELECT 'a1_3' AS from_code, 'a1_4' AS to_code
UNION ALL SELECT 'a2_4' AS from_code, 'a2_3' AS to_code
UNION ALL SELECT 'a1_4' AS from_code, 'a1_5' AS to_code
UNION ALL SELECT 'a2_5' AS from_code, 'a2_4' AS to_code
UNION ALL SELECT 'a1_5' AS from_code, 'a1_6' AS to_code
UNION ALL SELECT 'a2_6' AS from_code, 'a2_5' AS to_code
UNION ALL SELECT 'a1_6' AS from_code, 'a1_7' AS to_code
UNION ALL SELECT 'a2_7' AS from_code, 'a2_6' AS to_code
UNION ALL SELECT 'a1_7' AS from_code, 'a1_8' AS to_code
UNION ALL SELECT 'a2_8' AS from_code, 'a2_7' AS to_code
UNION ALL SELECT 'a1_8' AS from_code, 'a1_9' AS to_code
UNION ALL SELECT 'a2_9' AS from_code, 'a2_8' AS to_code
UNION ALL SELECT 'a1_9' AS from_code, 'a1_10' AS to_code
UNION ALL SELECT 'a2_10' AS from_code, 'a2_9' AS to_code
UNION ALL SELECT 'a1_10' AS from_code, 'a1_11' AS to_code
UNION ALL SELECT 'a2_11' AS from_code, 'a2_10' AS to_code
UNION ALL SELECT 'a1_11' AS from_code, 'a1_12' AS to_code
UNION ALL SELECT 'a2_12' AS from_code, 'a2_11' AS to_code
UNION ALL SELECT 'a1_12' AS from_code, 'a1_13' AS to_code
UNION ALL SELECT 'a2_13' AS from_code, 'a2_12' AS to_code
UNION ALL SELECT 'a1_13' AS from_code, 'a1_14' AS to_code
UNION ALL SELECT 'a2_14' AS from_code, 'a2_13' AS to_code
UNION ALL SELECT 'P_A01' AS from_code, 'a1_0' AS to_code
UNION ALL SELECT 'a1_0' AS from_code, 'P_A01' AS to_code
UNION ALL SELECT 'P_A02' AS from_code, 'a1_1' AS to_code
UNION ALL SELECT 'a1_1' AS from_code, 'P_A02' AS to_code
UNION ALL SELECT 'P_A03' AS from_code, 'a1_2' AS to_code
UNION ALL SELECT 'a1_2' AS from_code, 'P_A03' AS to_code
UNION ALL SELECT 'P_A04' AS from_code, 'a1_3' AS to_code
UNION ALL SELECT 'a1_3' AS from_code, 'P_A04' AS to_code
UNION ALL SELECT 'P_A05' AS from_code, 'a1_4' AS to_code
UNION ALL SELECT 'a1_4' AS from_code, 'P_A05' AS to_code
UNION ALL SELECT 'P_A06' AS from_code, 'a1_5' AS to_code
UNION ALL SELECT 'a1_5' AS from_code, 'P_A06' AS to_code
UNION ALL SELECT 'P_A07' AS from_code, 'a1_6' AS to_code
UNION ALL SELECT 'a1_6' AS from_code, 'P_A07' AS to_code
UNION ALL SELECT 'P_A08' AS from_code, 'a1_7' AS to_code
UNION ALL SELECT 'a1_7' AS from_code, 'P_A08' AS to_code
UNION ALL SELECT 'P_A09' AS from_code, 'a1_8' AS to_code
UNION ALL SELECT 'a1_8' AS from_code, 'P_A09' AS to_code
UNION ALL SELECT 'P_A10' AS from_code, 'a1_9' AS to_code
UNION ALL SELECT 'a1_9' AS from_code, 'P_A10' AS to_code
UNION ALL SELECT 'P_A11' AS from_code, 'a1_10' AS to_code
UNION ALL SELECT 'a1_10' AS from_code, 'P_A11' AS to_code
UNION ALL SELECT 'P_A12' AS from_code, 'a1_11' AS to_code
UNION ALL SELECT 'a1_11' AS from_code, 'P_A12' AS to_code
UNION ALL SELECT 'P_A13' AS from_code, 'a1_12' AS to_code
UNION ALL SELECT 'a1_12' AS from_code, 'P_A13' AS to_code
UNION ALL SELECT 'P_A14' AS from_code, 'a1_13' AS to_code
UNION ALL SELECT 'a1_13' AS from_code, 'P_A14' AS to_code
UNION ALL SELECT 'P_A15' AS from_code, 'a1_14' AS to_code
UNION ALL SELECT 'a1_14' AS from_code, 'P_A15' AS to_code
UNION ALL SELECT 'P_B01' AS from_code, 'a1_0' AS to_code
UNION ALL SELECT 'a1_0' AS from_code, 'P_B01' AS to_code
UNION ALL SELECT 'P_B02' AS from_code, 'a1_1' AS to_code
UNION ALL SELECT 'a1_1' AS from_code, 'P_B02' AS to_code
UNION ALL SELECT 'P_B03' AS from_code, 'a1_2' AS to_code
UNION ALL SELECT 'a1_2' AS from_code, 'P_B03' AS to_code
UNION ALL SELECT 'P_B04' AS from_code, 'a1_3' AS to_code
UNION ALL SELECT 'a1_3' AS from_code, 'P_B04' AS to_code
UNION ALL SELECT 'P_B05' AS from_code, 'a1_4' AS to_code
UNION ALL SELECT 'a1_4' AS from_code, 'P_B05' AS to_code
UNION ALL SELECT 'P_B06' AS from_code, 'a1_5' AS to_code
UNION ALL SELECT 'a1_5' AS from_code, 'P_B06' AS to_code
UNION ALL SELECT 'P_B07' AS from_code, 'a1_6' AS to_code
UNION ALL SELECT 'a1_6' AS from_code, 'P_B07' AS to_code
UNION ALL SELECT 'P_B08' AS from_code, 'a1_7' AS to_code
UNION ALL SELECT 'a1_7' AS from_code, 'P_B08' AS to_code
UNION ALL SELECT 'P_B09' AS from_code, 'a1_8' AS to_code
UNION ALL SELECT 'a1_8' AS from_code, 'P_B09' AS to_code
UNION ALL SELECT 'P_B10' AS from_code, 'a1_9' AS to_code
UNION ALL SELECT 'a1_9' AS from_code, 'P_B10' AS to_code
UNION ALL SELECT 'P_B11' AS from_code, 'a1_10' AS to_code
UNION ALL SELECT 'a1_10' AS from_code, 'P_B11' AS to_code
UNION ALL SELECT 'P_B12' AS from_code, 'a1_11' AS to_code
UNION ALL SELECT 'a1_11' AS from_code, 'P_B12' AS to_code
UNION ALL SELECT 'P_B13' AS from_code, 'a1_12' AS to_code
UNION ALL SELECT 'a1_12' AS from_code, 'P_B13' AS to_code
UNION ALL SELECT 'P_B14' AS from_code, 'a1_13' AS to_code
UNION ALL SELECT 'a1_13' AS from_code, 'P_B14' AS to_code
UNION ALL SELECT 'P_B15' AS from_code, 'a1_14' AS to_code
UNION ALL SELECT 'a1_14' AS from_code, 'P_B15' AS to_code
UNION ALL SELECT 'P_C01' AS from_code, 'a2_0' AS to_code
UNION ALL SELECT 'a2_0' AS from_code, 'P_C01' AS to_code
UNION ALL SELECT 'P_C02' AS from_code, 'a2_1' AS to_code
UNION ALL SELECT 'a2_1' AS from_code, 'P_C02' AS to_code
UNION ALL SELECT 'P_C03' AS from_code, 'a2_2' AS to_code
UNION ALL SELECT 'a2_2' AS from_code, 'P_C03' AS to_code
UNION ALL SELECT 'P_C04' AS from_code, 'a2_3' AS to_code
UNION ALL SELECT 'a2_3' AS from_code, 'P_C04' AS to_code
UNION ALL SELECT 'P_C05' AS from_code, 'a2_4' AS to_code
UNION ALL SELECT 'a2_4' AS from_code, 'P_C05' AS to_code
UNION ALL SELECT 'P_C06' AS from_code, 'a2_5' AS to_code
UNION ALL SELECT 'a2_5' AS from_code, 'P_C06' AS to_code
UNION ALL SELECT 'P_C07' AS from_code, 'a2_6' AS to_code
UNION ALL SELECT 'a2_6' AS from_code, 'P_C07' AS to_code
UNION ALL SELECT 'P_C08' AS from_code, 'a2_7' AS to_code
UNION ALL SELECT 'a2_7' AS from_code, 'P_C08' AS to_code
UNION ALL SELECT 'P_C09' AS from_code, 'a2_8' AS to_code
UNION ALL SELECT 'a2_8' AS from_code, 'P_C09' AS to_code
UNION ALL SELECT 'P_C10' AS from_code, 'a2_9' AS to_code
UNION ALL SELECT 'a2_9' AS from_code, 'P_C10' AS to_code
UNION ALL SELECT 'P_C11' AS from_code, 'a2_10' AS to_code
UNION ALL SELECT 'a2_10' AS from_code, 'P_C11' AS to_code
UNION ALL SELECT 'P_C12' AS from_code, 'a2_11' AS to_code
UNION ALL SELECT 'a2_11' AS from_code, 'P_C12' AS to_code
UNION ALL SELECT 'P_C13' AS from_code, 'a2_12' AS to_code
UNION ALL SELECT 'a2_12' AS from_code, 'P_C13' AS to_code
UNION ALL SELECT 'P_C14' AS from_code, 'a2_13' AS to_code
UNION ALL SELECT 'a2_13' AS from_code, 'P_C14' AS to_code
UNION ALL SELECT 'P_C15' AS from_code, 'a2_14' AS to_code
UNION ALL SELECT 'a2_14' AS from_code, 'P_C15' AS to_code
UNION ALL SELECT 'P_D01' AS from_code, 'a2_0' AS to_code
UNION ALL SELECT 'a2_0' AS from_code, 'P_D01' AS to_code
UNION ALL SELECT 'P_D02' AS from_code, 'a2_1' AS to_code
UNION ALL SELECT 'a2_1' AS from_code, 'P_D02' AS to_code
UNION ALL SELECT 'P_D03' AS from_code, 'a2_2' AS to_code
UNION ALL SELECT 'a2_2' AS from_code, 'P_D03' AS to_code
UNION ALL SELECT 'P_D04' AS from_code, 'a2_3' AS to_code
UNION ALL SELECT 'a2_3' AS from_code, 'P_D04' AS to_code
UNION ALL SELECT 'P_D05' AS from_code, 'a2_4' AS to_code
UNION ALL SELECT 'a2_4' AS from_code, 'P_D05' AS to_code
UNION ALL SELECT 'P_D06' AS from_code, 'a2_5' AS to_code
UNION ALL SELECT 'a2_5' AS from_code, 'P_D06' AS to_code
UNION ALL SELECT 'P_D07' AS from_code, 'a2_6' AS to_code
UNION ALL SELECT 'a2_6' AS from_code, 'P_D07' AS to_code
UNION ALL SELECT 'P_D08' AS from_code, 'a2_7' AS to_code
UNION ALL SELECT 'a2_7' AS from_code, 'P_D08' AS to_code
UNION ALL SELECT 'P_D09' AS from_code, 'a2_8' AS to_code
UNION ALL SELECT 'a2_8' AS from_code, 'P_D09' AS to_code
UNION ALL SELECT 'P_D10' AS from_code, 'a2_9' AS to_code
UNION ALL SELECT 'a2_9' AS from_code, 'P_D10' AS to_code
UNION ALL SELECT 'P_D11' AS from_code, 'a2_10' AS to_code
UNION ALL SELECT 'a2_10' AS from_code, 'P_D11' AS to_code
UNION ALL SELECT 'P_D12' AS from_code, 'a2_11' AS to_code
UNION ALL SELECT 'a2_11' AS from_code, 'P_D12' AS to_code
UNION ALL SELECT 'P_D13' AS from_code, 'a2_12' AS to_code
UNION ALL SELECT 'a2_12' AS from_code, 'P_D13' AS to_code
UNION ALL SELECT 'P_D14' AS from_code, 'a2_13' AS to_code
UNION ALL SELECT 'a2_13' AS from_code, 'P_D14' AS to_code
UNION ALL SELECT 'P_D15' AS from_code, 'a2_14' AS to_code
UNION ALL SELECT 'a2_14' AS from_code, 'P_D15' AS to_code
) v JOIN indoor_node f ON f.area_id = (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' LIMIT 1) AND f.node_code = v.from_code
JOIN indoor_node t ON t.area_id = (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' LIMIT 1) AND t.node_code = v.to_code;

INSERT INTO indoor_landmark (area_id, type, x, y, width, height, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' LIMIT 1), 'PILLAR', v.x, v.y, v.w, v.h, @rev, 0 FROM (
SELECT 20 AS x, 26 AS y, 1.6 AS w, 1.6 AS h
UNION ALL SELECT 48 AS x, 26 AS y, 1.6 AS w, 1.6 AS h
UNION ALL SELECT 62 AS x, 26 AS y, 1.6 AS w, 1.6 AS h
UNION ALL SELECT 76 AS x, 26 AS y, 1.6 AS w, 1.6 AS h
UNION ALL SELECT 16 AS x, 1.2 AS y, 1.2 AS w, 1.2 AS h
UNION ALL SELECT 86.6 AS x, 1.2 AS y, 1.2 AS w, 1.2 AS h
) v WHERE NOT EXISTS (SELECT 1 FROM indoor_landmark where area_id = (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' LIMIT 1) AND type = 'PILLAR');

INSERT INTO indoor_landmark (area_id, type, x, y, label, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' LIMIT 1), v.type, v.x, v.y, v.label, @rev, 0 FROM (
SELECT 'ENTRANCE' AS type, 1 AS x, 13 AS y, '入口' AS label
UNION ALL SELECT 'EXIT' AS type, 1 AS x, 39 AS y, '出口' AS label
UNION ALL SELECT 'ELEVATOR' AS type, 37.61 AS x, 26 AS y, '电梯厅' AS label
UNION ALL SELECT 'STAIRS' AS type, 15.61 AS x, 26 AS y, '楼梯' AS label
) v WHERE NOT EXISTS (SELECT 1 FROM indoor_landmark where area_id = (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' LIMIT 1) AND type IN ('ENTRANCE','EXIT','ELEVATOR','STAIRS'));

INSERT INTO beacon (area_id, uuid, major, minor, x, y, tx_power, status, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'gaoke' AND a.area_code = 'B2' LIMIT 1), v.uuid, v.major, v.minor, v.x, v.y, -59, 'ACTIVE', @rev, 0 FROM (
SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2000 AS minor, 6 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2001 AS minor, 18 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2002 AS minor, 30 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2003 AS minor, 42 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2004 AS minor, 54 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2005 AS minor, 66 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2006 AS minor, 78 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2007 AS minor, 90 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2008 AS minor, 6 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2009 AS minor, 18 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2010 AS minor, 30 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2011 AS minor, 42 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2012 AS minor, 54 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2013 AS minor, 66 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2014 AS minor, 78 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2015 AS minor, 90 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2016 AS minor, 6 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2017 AS minor, 18 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2018 AS minor, 30 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2019 AS minor, 42 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2020 AS minor, 54 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2021 AS minor, 66 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2022 AS minor, 78 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2023 AS minor, 90 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2024 AS minor, 6 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2025 AS minor, 18 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2026 AS minor, 30 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2027 AS minor, 42 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2028 AS minor, 54 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2029 AS minor, 66 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2030 AS minor, 78 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 15087 AS major, 2031 AS minor, 90 AS x, 42 AS y
) v
ON DUPLICATE KEY UPDATE area_id = VALUES(area_id), x = VALUES(x), y = VALUES(y), deleted = 0, rev = VALUES(rev);

-- ---------------------------------------------------------------- 武汉慧谷时空-门前停车场
INSERT INTO parking_lot (lot_code, lot_name, address, longitude, latitude, business_hours, total_spaces, status, remark, rev, deleted)
SELECT 'huigu', '武汉慧谷时空-门前停车场', '武汉市洪山区珞喻东路 4 号（珞喻东路与佳园路交叉口）', 114.4288, 30.5078, '24 小时开放', 120, 0, '存量车场（种子数据）', @rev, 0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM parking_lot WHERE lot_code = 'huigu');
UPDATE parking_lot SET price_description = '首小时 5 元，之后 2.5 元/小时，24 小时封顶 35 元', tags = '已接入室内导航|预约优先入场|靠近写字楼入口',
  entrance_name = '珞喻东路入口', geo_fence_meters = 50, entry_floor_id = 'B1', nav_enabled = 1,
  total_spaces = 120, rev = @rev WHERE lot_code = 'huigu';

DELETE b FROM beacon b JOIN parking_area a ON b.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id
WHERE l.lot_code = 'huigu' AND b.uuid = 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AND b.minor < 1000;

-- huigu B1
INSERT INTO parking_area (lot_id, area_name, area_code, floor_no, sort, remark, plan_width_px, plan_height_px, meters_per_px, entry_node_code, exit_node_code, nav_status, rev, deleted)
SELECT l.id, 'B1 层', 'B1', 'B1', 1, '室内导航楼层', 1432, 1080, 0.05, 'entry', 'exit', 'PUBLISHED', @rev, 0
FROM parking_lot l WHERE l.lot_code = 'huigu'
  AND NOT EXISTS (SELECT 1 FROM parking_area a WHERE a.lot_id = l.id AND a.area_code = 'B1');
UPDATE parking_area a JOIN parking_lot l ON a.lot_id = l.id SET a.plan_width_px = 1432, a.plan_height_px = 1080, a.meters_per_px = 0.05, a.entry_node_code = 'entry', a.exit_node_code = 'exit', a.nav_status = 'PUBLISHED', a.rev = @rev WHERE l.lot_code = 'huigu' AND a.area_code = 'B1';

INSERT INTO parking_space (lot_id, area_id, space_no, space_type, status, x_coordinate, y_coordinate, width, height, near_elevator, position_desc, node_code, rev, deleted)
SELECT l.id, (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' LIMIT 1), v.space_no, v.space_type, 'FREE', v.x, v.y, v.w, v.h, v.near_elevator, v.position_desc, v.node_code, @rev, 0
FROM parking_lot l JOIN (
SELECT 'A01' AS space_no, 'STANDARD' AS space_type, 14 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_A01' AS node_code
UNION ALL SELECT 'A02' AS space_no, 'STANDARD' AS space_type, 19 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_A02' AS node_code
UNION ALL SELECT 'A03' AS space_no, 'STANDARD' AS space_type, 24 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_A03' AS node_code
UNION ALL SELECT 'A04' AS space_no, 'STANDARD' AS space_type, 29 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_A04' AS node_code
UNION ALL SELECT 'A05' AS space_no, 'STANDARD' AS space_type, 34 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_A05' AS node_code
UNION ALL SELECT 'A06' AS space_no, 'CHARGING' AS space_type, 39 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B1' AS position_desc, 'P_A06' AS node_code
UNION ALL SELECT 'A07' AS space_no, 'STANDARD' AS space_type, 44 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B1' AS position_desc, 'P_A07' AS node_code
UNION ALL SELECT 'A08' AS space_no, 'STANDARD' AS space_type, 49 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_A08' AS node_code
UNION ALL SELECT 'A09' AS space_no, 'STANDARD' AS space_type, 54 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_A09' AS node_code
UNION ALL SELECT 'A10' AS space_no, 'STANDARD' AS space_type, 59 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_A10' AS node_code
UNION ALL SELECT 'B01' AS space_no, 'STANDARD' AS space_type, 14 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_B01' AS node_code
UNION ALL SELECT 'B02' AS space_no, 'STANDARD' AS space_type, 19 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_B02' AS node_code
UNION ALL SELECT 'B03' AS space_no, 'CHARGING' AS space_type, 24 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_B03' AS node_code
UNION ALL SELECT 'B04' AS space_no, 'STANDARD' AS space_type, 29 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_B04' AS node_code
UNION ALL SELECT 'B05' AS space_no, 'STANDARD' AS space_type, 34 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_B05' AS node_code
UNION ALL SELECT 'B06' AS space_no, 'STANDARD' AS space_type, 39 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B2' AS position_desc, 'P_B06' AS node_code
UNION ALL SELECT 'B07' AS space_no, 'STANDARD' AS space_type, 44 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B2' AS position_desc, 'P_B07' AS node_code
UNION ALL SELECT 'B08' AS space_no, 'STANDARD' AS space_type, 49 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_B08' AS node_code
UNION ALL SELECT 'B09' AS space_no, 'STANDARD' AS space_type, 54 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_B09' AS node_code
UNION ALL SELECT 'B10' AS space_no, 'CHARGING' AS space_type, 59 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_B10' AS node_code
UNION ALL SELECT 'C01' AS space_no, 'STANDARD' AS space_type, 14 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_C01' AS node_code
UNION ALL SELECT 'C02' AS space_no, 'STANDARD' AS space_type, 19 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_C02' AS node_code
UNION ALL SELECT 'C03' AS space_no, 'STANDARD' AS space_type, 24 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_C03' AS node_code
UNION ALL SELECT 'C04' AS space_no, 'STANDARD' AS space_type, 29 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_C04' AS node_code
UNION ALL SELECT 'C05' AS space_no, 'STANDARD' AS space_type, 34 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_C05' AS node_code
UNION ALL SELECT 'C06' AS space_no, 'STANDARD' AS space_type, 39 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B3' AS position_desc, 'P_C06' AS node_code
UNION ALL SELECT 'C07' AS space_no, 'CHARGING' AS space_type, 44 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B3' AS position_desc, 'P_C07' AS node_code
UNION ALL SELECT 'C08' AS space_no, 'STANDARD' AS space_type, 49 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_C08' AS node_code
UNION ALL SELECT 'C09' AS space_no, 'STANDARD' AS space_type, 54 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_C09' AS node_code
UNION ALL SELECT 'C10' AS space_no, 'STANDARD' AS space_type, 59 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_C10' AS node_code
UNION ALL SELECT 'D01' AS space_no, 'STANDARD' AS space_type, 14 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_D01' AS node_code
UNION ALL SELECT 'D02' AS space_no, 'STANDARD' AS space_type, 19 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_D02' AS node_code
UNION ALL SELECT 'D03' AS space_no, 'STANDARD' AS space_type, 24 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_D03' AS node_code
UNION ALL SELECT 'D04' AS space_no, 'CHARGING' AS space_type, 29 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_D04' AS node_code
UNION ALL SELECT 'D05' AS space_no, 'STANDARD' AS space_type, 34 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_D05' AS node_code
UNION ALL SELECT 'D06' AS space_no, 'STANDARD' AS space_type, 39 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B4' AS position_desc, 'P_D06' AS node_code
UNION ALL SELECT 'D07' AS space_no, 'STANDARD' AS space_type, 44 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B4' AS position_desc, 'P_D07' AS node_code
UNION ALL SELECT 'D08' AS space_no, 'STANDARD' AS space_type, 49 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_D08' AS node_code
UNION ALL SELECT 'D09' AS space_no, 'STANDARD' AS space_type, 54 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_D09' AS node_code
UNION ALL SELECT 'D10' AS space_no, 'STANDARD' AS space_type, 59 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_D10' AS node_code
) v WHERE l.lot_code = 'huigu'
ON DUPLICATE KEY UPDATE x_coordinate = VALUES(x_coordinate), y_coordinate = VALUES(y_coordinate), width = VALUES(width), height = VALUES(height), near_elevator = VALUES(near_elevator), position_desc = VALUES(position_desc), node_code = VALUES(node_code), rev = VALUES(rev);

INSERT INTO indoor_node (area_id, node_code, node_type, x, y, space_id, label, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' LIMIT 1), v.node_code, v.node_type, v.x, v.y, v.space_id, v.label, @rev, 0 FROM (
SELECT 'a1_left' AS node_code, 'CORRIDOR' AS node_type, 8 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_left' AS node_code, 'CORRIDOR' AS node_type, 8 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_right' AS node_code, 'CORRIDOR' AS node_type, 67.6 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_right' AS node_code, 'CORRIDOR' AS node_type, 67.6 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'entry' AS node_code, 'ENTRANCE' AS node_type, 1 AS x, 13 AS y, NULL AS space_id, '入口' AS label
UNION ALL SELECT 'exit' AS node_code, 'EXIT' AS node_type, 1 AS x, 39 AS y, NULL AS space_id, '出口' AS label
UNION ALL SELECT 'a1_0' AS node_code, 'CORRIDOR' AS node_type, 16.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_0' AS node_code, 'CORRIDOR' AS node_type, 16.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_1' AS node_code, 'CORRIDOR' AS node_type, 21.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_1' AS node_code, 'CORRIDOR' AS node_type, 21.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_2' AS node_code, 'CORRIDOR' AS node_type, 26.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_2' AS node_code, 'CORRIDOR' AS node_type, 26.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_3' AS node_code, 'CORRIDOR' AS node_type, 31.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_3' AS node_code, 'CORRIDOR' AS node_type, 31.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_4' AS node_code, 'CORRIDOR' AS node_type, 36.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_4' AS node_code, 'CORRIDOR' AS node_type, 36.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_5' AS node_code, 'CORRIDOR' AS node_type, 41.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_5' AS node_code, 'CORRIDOR' AS node_type, 41.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_6' AS node_code, 'CORRIDOR' AS node_type, 46.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_6' AS node_code, 'CORRIDOR' AS node_type, 46.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_7' AS node_code, 'CORRIDOR' AS node_type, 51.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_7' AS node_code, 'CORRIDOR' AS node_type, 51.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_8' AS node_code, 'CORRIDOR' AS node_type, 56.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_8' AS node_code, 'CORRIDOR' AS node_type, 56.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_9' AS node_code, 'CORRIDOR' AS node_type, 61.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_9' AS node_code, 'CORRIDOR' AS node_type, 61.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'P_A01' AS node_code, 'SPOT' AS node_type, 16.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'A01' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A02' AS node_code, 'SPOT' AS node_type, 21.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'A02' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A03' AS node_code, 'SPOT' AS node_type, 26.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'A03' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A04' AS node_code, 'SPOT' AS node_type, 31.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'A04' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A05' AS node_code, 'SPOT' AS node_type, 36.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'A05' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A06' AS node_code, 'SPOT' AS node_type, 41.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'A06' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A07' AS node_code, 'SPOT' AS node_type, 46.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'A07' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A08' AS node_code, 'SPOT' AS node_type, 51.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'A08' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A09' AS node_code, 'SPOT' AS node_type, 56.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'A09' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A10' AS node_code, 'SPOT' AS node_type, 61.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'A10' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B01' AS node_code, 'SPOT' AS node_type, 16.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'B01' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B02' AS node_code, 'SPOT' AS node_type, 21.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'B02' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B03' AS node_code, 'SPOT' AS node_type, 26.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'B03' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B04' AS node_code, 'SPOT' AS node_type, 31.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'B04' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B05' AS node_code, 'SPOT' AS node_type, 36.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'B05' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B06' AS node_code, 'SPOT' AS node_type, 41.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'B06' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B07' AS node_code, 'SPOT' AS node_type, 46.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'B07' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B08' AS node_code, 'SPOT' AS node_type, 51.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'B08' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B09' AS node_code, 'SPOT' AS node_type, 56.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'B09' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B10' AS node_code, 'SPOT' AS node_type, 61.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'B10' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C01' AS node_code, 'SPOT' AS node_type, 16.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'C01' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C02' AS node_code, 'SPOT' AS node_type, 21.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'C02' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C03' AS node_code, 'SPOT' AS node_type, 26.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'C03' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C04' AS node_code, 'SPOT' AS node_type, 31.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'C04' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C05' AS node_code, 'SPOT' AS node_type, 36.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'C05' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C06' AS node_code, 'SPOT' AS node_type, 41.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'C06' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C07' AS node_code, 'SPOT' AS node_type, 46.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'C07' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C08' AS node_code, 'SPOT' AS node_type, 51.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'C08' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C09' AS node_code, 'SPOT' AS node_type, 56.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'C09' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C10' AS node_code, 'SPOT' AS node_type, 61.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'C10' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D01' AS node_code, 'SPOT' AS node_type, 16.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'D01' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D02' AS node_code, 'SPOT' AS node_type, 21.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'D02' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D03' AS node_code, 'SPOT' AS node_type, 26.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'D03' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D04' AS node_code, 'SPOT' AS node_type, 31.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'D04' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D05' AS node_code, 'SPOT' AS node_type, 36.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'D05' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D06' AS node_code, 'SPOT' AS node_type, 41.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'D06' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D07' AS node_code, 'SPOT' AS node_type, 46.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'D07' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D08' AS node_code, 'SPOT' AS node_type, 51.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'D08' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D09' AS node_code, 'SPOT' AS node_type, 56.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'D09' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D10' AS node_code, 'SPOT' AS node_type, 61.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' AND s.space_no = 'D10' LIMIT 1) AS space_id, NULL AS label
) v
ON DUPLICATE KEY UPDATE node_type = VALUES(node_type), x = VALUES(x), y = VALUES(y), space_id = VALUES(space_id), label = VALUES(label), deleted = 0, rev = VALUES(rev);

INSERT IGNORE INTO indoor_edge (area_id, from_node_id, to_node_id, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' LIMIT 1), f.id, t.id, @rev, 0 FROM (
SELECT 'a1_left' AS from_code, 'a2_left' AS to_code
UNION ALL SELECT 'a1_right' AS from_code, 'a2_right' AS to_code
UNION ALL SELECT 'entry' AS from_code, 'a1_left' AS to_code
UNION ALL SELECT 'a2_left' AS from_code, 'exit' AS to_code
UNION ALL SELECT 'a1_left' AS from_code, 'a1_0' AS to_code
UNION ALL SELECT 'a1_9' AS from_code, 'a1_right' AS to_code
UNION ALL SELECT 'a2_right' AS from_code, 'a2_9' AS to_code
UNION ALL SELECT 'a2_0' AS from_code, 'a2_left' AS to_code
UNION ALL SELECT 'a1_0' AS from_code, 'a1_1' AS to_code
UNION ALL SELECT 'a2_1' AS from_code, 'a2_0' AS to_code
UNION ALL SELECT 'a1_1' AS from_code, 'a1_2' AS to_code
UNION ALL SELECT 'a2_2' AS from_code, 'a2_1' AS to_code
UNION ALL SELECT 'a1_2' AS from_code, 'a1_3' AS to_code
UNION ALL SELECT 'a2_3' AS from_code, 'a2_2' AS to_code
UNION ALL SELECT 'a1_3' AS from_code, 'a1_4' AS to_code
UNION ALL SELECT 'a2_4' AS from_code, 'a2_3' AS to_code
UNION ALL SELECT 'a1_4' AS from_code, 'a1_5' AS to_code
UNION ALL SELECT 'a2_5' AS from_code, 'a2_4' AS to_code
UNION ALL SELECT 'a1_5' AS from_code, 'a1_6' AS to_code
UNION ALL SELECT 'a2_6' AS from_code, 'a2_5' AS to_code
UNION ALL SELECT 'a1_6' AS from_code, 'a1_7' AS to_code
UNION ALL SELECT 'a2_7' AS from_code, 'a2_6' AS to_code
UNION ALL SELECT 'a1_7' AS from_code, 'a1_8' AS to_code
UNION ALL SELECT 'a2_8' AS from_code, 'a2_7' AS to_code
UNION ALL SELECT 'a1_8' AS from_code, 'a1_9' AS to_code
UNION ALL SELECT 'a2_9' AS from_code, 'a2_8' AS to_code
UNION ALL SELECT 'P_A01' AS from_code, 'a1_0' AS to_code
UNION ALL SELECT 'a1_0' AS from_code, 'P_A01' AS to_code
UNION ALL SELECT 'P_A02' AS from_code, 'a1_1' AS to_code
UNION ALL SELECT 'a1_1' AS from_code, 'P_A02' AS to_code
UNION ALL SELECT 'P_A03' AS from_code, 'a1_2' AS to_code
UNION ALL SELECT 'a1_2' AS from_code, 'P_A03' AS to_code
UNION ALL SELECT 'P_A04' AS from_code, 'a1_3' AS to_code
UNION ALL SELECT 'a1_3' AS from_code, 'P_A04' AS to_code
UNION ALL SELECT 'P_A05' AS from_code, 'a1_4' AS to_code
UNION ALL SELECT 'a1_4' AS from_code, 'P_A05' AS to_code
UNION ALL SELECT 'P_A06' AS from_code, 'a1_5' AS to_code
UNION ALL SELECT 'a1_5' AS from_code, 'P_A06' AS to_code
UNION ALL SELECT 'P_A07' AS from_code, 'a1_6' AS to_code
UNION ALL SELECT 'a1_6' AS from_code, 'P_A07' AS to_code
UNION ALL SELECT 'P_A08' AS from_code, 'a1_7' AS to_code
UNION ALL SELECT 'a1_7' AS from_code, 'P_A08' AS to_code
UNION ALL SELECT 'P_A09' AS from_code, 'a1_8' AS to_code
UNION ALL SELECT 'a1_8' AS from_code, 'P_A09' AS to_code
UNION ALL SELECT 'P_A10' AS from_code, 'a1_9' AS to_code
UNION ALL SELECT 'a1_9' AS from_code, 'P_A10' AS to_code
UNION ALL SELECT 'P_B01' AS from_code, 'a1_0' AS to_code
UNION ALL SELECT 'a1_0' AS from_code, 'P_B01' AS to_code
UNION ALL SELECT 'P_B02' AS from_code, 'a1_1' AS to_code
UNION ALL SELECT 'a1_1' AS from_code, 'P_B02' AS to_code
UNION ALL SELECT 'P_B03' AS from_code, 'a1_2' AS to_code
UNION ALL SELECT 'a1_2' AS from_code, 'P_B03' AS to_code
UNION ALL SELECT 'P_B04' AS from_code, 'a1_3' AS to_code
UNION ALL SELECT 'a1_3' AS from_code, 'P_B04' AS to_code
UNION ALL SELECT 'P_B05' AS from_code, 'a1_4' AS to_code
UNION ALL SELECT 'a1_4' AS from_code, 'P_B05' AS to_code
UNION ALL SELECT 'P_B06' AS from_code, 'a1_5' AS to_code
UNION ALL SELECT 'a1_5' AS from_code, 'P_B06' AS to_code
UNION ALL SELECT 'P_B07' AS from_code, 'a1_6' AS to_code
UNION ALL SELECT 'a1_6' AS from_code, 'P_B07' AS to_code
UNION ALL SELECT 'P_B08' AS from_code, 'a1_7' AS to_code
UNION ALL SELECT 'a1_7' AS from_code, 'P_B08' AS to_code
UNION ALL SELECT 'P_B09' AS from_code, 'a1_8' AS to_code
UNION ALL SELECT 'a1_8' AS from_code, 'P_B09' AS to_code
UNION ALL SELECT 'P_B10' AS from_code, 'a1_9' AS to_code
UNION ALL SELECT 'a1_9' AS from_code, 'P_B10' AS to_code
UNION ALL SELECT 'P_C01' AS from_code, 'a2_0' AS to_code
UNION ALL SELECT 'a2_0' AS from_code, 'P_C01' AS to_code
UNION ALL SELECT 'P_C02' AS from_code, 'a2_1' AS to_code
UNION ALL SELECT 'a2_1' AS from_code, 'P_C02' AS to_code
UNION ALL SELECT 'P_C03' AS from_code, 'a2_2' AS to_code
UNION ALL SELECT 'a2_2' AS from_code, 'P_C03' AS to_code
UNION ALL SELECT 'P_C04' AS from_code, 'a2_3' AS to_code
UNION ALL SELECT 'a2_3' AS from_code, 'P_C04' AS to_code
UNION ALL SELECT 'P_C05' AS from_code, 'a2_4' AS to_code
UNION ALL SELECT 'a2_4' AS from_code, 'P_C05' AS to_code
UNION ALL SELECT 'P_C06' AS from_code, 'a2_5' AS to_code
UNION ALL SELECT 'a2_5' AS from_code, 'P_C06' AS to_code
UNION ALL SELECT 'P_C07' AS from_code, 'a2_6' AS to_code
UNION ALL SELECT 'a2_6' AS from_code, 'P_C07' AS to_code
UNION ALL SELECT 'P_C08' AS from_code, 'a2_7' AS to_code
UNION ALL SELECT 'a2_7' AS from_code, 'P_C08' AS to_code
UNION ALL SELECT 'P_C09' AS from_code, 'a2_8' AS to_code
UNION ALL SELECT 'a2_8' AS from_code, 'P_C09' AS to_code
UNION ALL SELECT 'P_C10' AS from_code, 'a2_9' AS to_code
UNION ALL SELECT 'a2_9' AS from_code, 'P_C10' AS to_code
UNION ALL SELECT 'P_D01' AS from_code, 'a2_0' AS to_code
UNION ALL SELECT 'a2_0' AS from_code, 'P_D01' AS to_code
UNION ALL SELECT 'P_D02' AS from_code, 'a2_1' AS to_code
UNION ALL SELECT 'a2_1' AS from_code, 'P_D02' AS to_code
UNION ALL SELECT 'P_D03' AS from_code, 'a2_2' AS to_code
UNION ALL SELECT 'a2_2' AS from_code, 'P_D03' AS to_code
UNION ALL SELECT 'P_D04' AS from_code, 'a2_3' AS to_code
UNION ALL SELECT 'a2_3' AS from_code, 'P_D04' AS to_code
UNION ALL SELECT 'P_D05' AS from_code, 'a2_4' AS to_code
UNION ALL SELECT 'a2_4' AS from_code, 'P_D05' AS to_code
UNION ALL SELECT 'P_D06' AS from_code, 'a2_5' AS to_code
UNION ALL SELECT 'a2_5' AS from_code, 'P_D06' AS to_code
UNION ALL SELECT 'P_D07' AS from_code, 'a2_6' AS to_code
UNION ALL SELECT 'a2_6' AS from_code, 'P_D07' AS to_code
UNION ALL SELECT 'P_D08' AS from_code, 'a2_7' AS to_code
UNION ALL SELECT 'a2_7' AS from_code, 'P_D08' AS to_code
UNION ALL SELECT 'P_D09' AS from_code, 'a2_8' AS to_code
UNION ALL SELECT 'a2_8' AS from_code, 'P_D09' AS to_code
UNION ALL SELECT 'P_D10' AS from_code, 'a2_9' AS to_code
UNION ALL SELECT 'a2_9' AS from_code, 'P_D10' AS to_code
) v JOIN indoor_node f ON f.area_id = (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' LIMIT 1) AND f.node_code = v.from_code
JOIN indoor_node t ON t.area_id = (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' LIMIT 1) AND t.node_code = v.to_code;

INSERT INTO indoor_landmark (area_id, type, x, y, width, height, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' LIMIT 1), 'PILLAR', v.x, v.y, v.w, v.h, @rev, 0 FROM (
SELECT 48 AS x, 26 AS y, 1.6 AS w, 1.6 AS h
UNION ALL SELECT 62 AS x, 26 AS y, 1.6 AS w, 1.6 AS h
UNION ALL SELECT 16 AS x, 1.2 AS y, 1.2 AS w, 1.2 AS h
UNION ALL SELECT 61.6 AS x, 1.2 AS y, 1.2 AS w, 1.2 AS h
) v WHERE NOT EXISTS (SELECT 1 FROM indoor_landmark where area_id = (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' LIMIT 1) AND type = 'PILLAR');

INSERT INTO indoor_landmark (area_id, type, x, y, label, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' LIMIT 1), v.type, v.x, v.y, v.label, @rev, 0 FROM (
SELECT 'ENTRANCE' AS type, 1 AS x, 13 AS y, '入口' AS label
UNION ALL SELECT 'EXIT' AS type, 1 AS x, 39 AS y, '出口' AS label
UNION ALL SELECT 'ELEVATOR' AS type, 25.88 AS x, 26 AS y, '电梯厅' AS label
UNION ALL SELECT 'STAIRS' AS type, 14 AS x, 26 AS y, '楼梯' AS label
) v WHERE NOT EXISTS (SELECT 1 FROM indoor_landmark where area_id = (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' LIMIT 1) AND type IN ('ENTRANCE','EXIT','ELEVATOR','STAIRS'));

INSERT INTO beacon (area_id, uuid, major, minor, x, y, tx_power, status, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B1' LIMIT 1), v.uuid, v.major, v.minor, v.x, v.y, -59, 'ACTIVE', @rev, 0 FROM (
SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1000 AS minor, 6 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1001 AS minor, 18 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1002 AS minor, 30 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1003 AS minor, 42 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1004 AS minor, 54 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1005 AS minor, 66 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1006 AS minor, 6 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1007 AS minor, 18 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1008 AS minor, 30 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1009 AS minor, 42 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1010 AS minor, 54 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1011 AS minor, 66 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1012 AS minor, 6 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1013 AS minor, 18 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1014 AS minor, 30 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1015 AS minor, 42 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1016 AS minor, 54 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1017 AS minor, 66 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1018 AS minor, 6 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1019 AS minor, 18 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1020 AS minor, 30 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1021 AS minor, 42 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1022 AS minor, 54 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 1023 AS minor, 66 AS x, 42 AS y
) v
ON DUPLICATE KEY UPDATE area_id = VALUES(area_id), x = VALUES(x), y = VALUES(y), deleted = 0, rev = VALUES(rev);

-- huigu B2
INSERT INTO parking_area (lot_id, area_name, area_code, floor_no, sort, remark, plan_width_px, plan_height_px, meters_per_px, entry_node_code, exit_node_code, nav_status, rev, deleted)
SELECT l.id, 'B2 层', 'B2', 'B2', 2, '室内导航楼层', 1432, 1080, 0.05, 'entry', 'exit', 'PUBLISHED', @rev, 0
FROM parking_lot l WHERE l.lot_code = 'huigu'
  AND NOT EXISTS (SELECT 1 FROM parking_area a WHERE a.lot_id = l.id AND a.area_code = 'B2');
UPDATE parking_area a JOIN parking_lot l ON a.lot_id = l.id SET a.plan_width_px = 1432, a.plan_height_px = 1080, a.meters_per_px = 0.05, a.entry_node_code = 'entry', a.exit_node_code = 'exit', a.nav_status = 'PUBLISHED', a.rev = @rev WHERE l.lot_code = 'huigu' AND a.area_code = 'B2';

INSERT INTO parking_space (lot_id, area_id, space_no, space_type, status, x_coordinate, y_coordinate, width, height, near_elevator, position_desc, node_code, rev, deleted)
SELECT l.id, (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' LIMIT 1), v.space_no, v.space_type, 'FREE', v.x, v.y, v.w, v.h, v.near_elevator, v.position_desc, v.node_code, @rev, 0
FROM parking_lot l JOIN (
SELECT 'A01' AS space_no, 'STANDARD' AS space_type, 14 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_A01' AS node_code
UNION ALL SELECT 'A02' AS space_no, 'STANDARD' AS space_type, 19 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_A02' AS node_code
UNION ALL SELECT 'A03' AS space_no, 'STANDARD' AS space_type, 24 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_A03' AS node_code
UNION ALL SELECT 'A04' AS space_no, 'CHARGING' AS space_type, 29 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B1' AS position_desc, 'P_A04' AS node_code
UNION ALL SELECT 'A05' AS space_no, 'STANDARD' AS space_type, 34 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_A05' AS node_code
UNION ALL SELECT 'A06' AS space_no, 'STANDARD' AS space_type, 39 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_A06' AS node_code
UNION ALL SELECT 'A07' AS space_no, 'STANDARD' AS space_type, 44 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_A07' AS node_code
UNION ALL SELECT 'A08' AS space_no, 'STANDARD' AS space_type, 49 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_A08' AS node_code
UNION ALL SELECT 'A09' AS space_no, 'STANDARD' AS space_type, 54 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_A09' AS node_code
UNION ALL SELECT 'A10' AS space_no, 'STANDARD' AS space_type, 59 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_A10' AS node_code
UNION ALL SELECT 'B01' AS space_no, 'CHARGING' AS space_type, 14 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_B01' AS node_code
UNION ALL SELECT 'B02' AS space_no, 'STANDARD' AS space_type, 19 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_B02' AS node_code
UNION ALL SELECT 'B03' AS space_no, 'STANDARD' AS space_type, 24 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_B03' AS node_code
UNION ALL SELECT 'B04' AS space_no, 'STANDARD' AS space_type, 29 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B2' AS position_desc, 'P_B04' AS node_code
UNION ALL SELECT 'B05' AS space_no, 'STANDARD' AS space_type, 34 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_B05' AS node_code
UNION ALL SELECT 'B06' AS space_no, 'STANDARD' AS space_type, 39 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_B06' AS node_code
UNION ALL SELECT 'B07' AS space_no, 'STANDARD' AS space_type, 44 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_B07' AS node_code
UNION ALL SELECT 'B08' AS space_no, 'CHARGING' AS space_type, 49 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_B08' AS node_code
UNION ALL SELECT 'B09' AS space_no, 'STANDARD' AS space_type, 54 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_B09' AS node_code
UNION ALL SELECT 'B10' AS space_no, 'STANDARD' AS space_type, 59 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_B10' AS node_code
UNION ALL SELECT 'C01' AS space_no, 'STANDARD' AS space_type, 14 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_C01' AS node_code
UNION ALL SELECT 'C02' AS space_no, 'STANDARD' AS space_type, 19 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_C02' AS node_code
UNION ALL SELECT 'C03' AS space_no, 'STANDARD' AS space_type, 24 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_C03' AS node_code
UNION ALL SELECT 'C04' AS space_no, 'STANDARD' AS space_type, 29 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B3' AS position_desc, 'P_C04' AS node_code
UNION ALL SELECT 'C05' AS space_no, 'CHARGING' AS space_type, 34 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_C05' AS node_code
UNION ALL SELECT 'C06' AS space_no, 'STANDARD' AS space_type, 39 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_C06' AS node_code
UNION ALL SELECT 'C07' AS space_no, 'STANDARD' AS space_type, 44 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_C07' AS node_code
UNION ALL SELECT 'C08' AS space_no, 'STANDARD' AS space_type, 49 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_C08' AS node_code
UNION ALL SELECT 'C09' AS space_no, 'STANDARD' AS space_type, 54 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_C09' AS node_code
UNION ALL SELECT 'C10' AS space_no, 'STANDARD' AS space_type, 59 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_C10' AS node_code
UNION ALL SELECT 'D01' AS space_no, 'STANDARD' AS space_type, 14 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_D01' AS node_code
UNION ALL SELECT 'D02' AS space_no, 'CHARGING' AS space_type, 19 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_D02' AS node_code
UNION ALL SELECT 'D03' AS space_no, 'STANDARD' AS space_type, 24 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_D03' AS node_code
UNION ALL SELECT 'D04' AS space_no, 'STANDARD' AS space_type, 29 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '场内中部区域，靠近承重柱 B4' AS position_desc, 'P_D04' AS node_code
UNION ALL SELECT 'D05' AS space_no, 'STANDARD' AS space_type, 34 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_D05' AS node_code
UNION ALL SELECT 'D06' AS space_no, 'STANDARD' AS space_type, 39 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_D06' AS node_code
UNION ALL SELECT 'D07' AS space_no, 'STANDARD' AS space_type, 44 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_D07' AS node_code
UNION ALL SELECT 'D08' AS space_no, 'STANDARD' AS space_type, 49 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_D08' AS node_code
UNION ALL SELECT 'D09' AS space_no, 'CHARGING' AS space_type, 54 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_D09' AS node_code
UNION ALL SELECT 'D10' AS space_no, 'STANDARD' AS space_type, 59 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_D10' AS node_code
) v WHERE l.lot_code = 'huigu'
ON DUPLICATE KEY UPDATE x_coordinate = VALUES(x_coordinate), y_coordinate = VALUES(y_coordinate), width = VALUES(width), height = VALUES(height), near_elevator = VALUES(near_elevator), position_desc = VALUES(position_desc), node_code = VALUES(node_code), rev = VALUES(rev);

INSERT INTO indoor_node (area_id, node_code, node_type, x, y, space_id, label, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' LIMIT 1), v.node_code, v.node_type, v.x, v.y, v.space_id, v.label, @rev, 0 FROM (
SELECT 'a1_left' AS node_code, 'CORRIDOR' AS node_type, 8 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_left' AS node_code, 'CORRIDOR' AS node_type, 8 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_right' AS node_code, 'CORRIDOR' AS node_type, 67.6 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_right' AS node_code, 'CORRIDOR' AS node_type, 67.6 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'entry' AS node_code, 'ENTRANCE' AS node_type, 1 AS x, 13 AS y, NULL AS space_id, '入口' AS label
UNION ALL SELECT 'exit' AS node_code, 'EXIT' AS node_type, 1 AS x, 39 AS y, NULL AS space_id, '出口' AS label
UNION ALL SELECT 'a1_0' AS node_code, 'CORRIDOR' AS node_type, 16.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_0' AS node_code, 'CORRIDOR' AS node_type, 16.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_1' AS node_code, 'CORRIDOR' AS node_type, 21.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_1' AS node_code, 'CORRIDOR' AS node_type, 21.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_2' AS node_code, 'CORRIDOR' AS node_type, 26.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_2' AS node_code, 'CORRIDOR' AS node_type, 26.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_3' AS node_code, 'CORRIDOR' AS node_type, 31.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_3' AS node_code, 'CORRIDOR' AS node_type, 31.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_4' AS node_code, 'CORRIDOR' AS node_type, 36.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_4' AS node_code, 'CORRIDOR' AS node_type, 36.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_5' AS node_code, 'CORRIDOR' AS node_type, 41.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_5' AS node_code, 'CORRIDOR' AS node_type, 41.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_6' AS node_code, 'CORRIDOR' AS node_type, 46.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_6' AS node_code, 'CORRIDOR' AS node_type, 46.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_7' AS node_code, 'CORRIDOR' AS node_type, 51.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_7' AS node_code, 'CORRIDOR' AS node_type, 51.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_8' AS node_code, 'CORRIDOR' AS node_type, 56.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_8' AS node_code, 'CORRIDOR' AS node_type, 56.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_9' AS node_code, 'CORRIDOR' AS node_type, 61.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_9' AS node_code, 'CORRIDOR' AS node_type, 61.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'P_A01' AS node_code, 'SPOT' AS node_type, 16.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'A01' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A02' AS node_code, 'SPOT' AS node_type, 21.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'A02' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A03' AS node_code, 'SPOT' AS node_type, 26.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'A03' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A04' AS node_code, 'SPOT' AS node_type, 31.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'A04' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A05' AS node_code, 'SPOT' AS node_type, 36.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'A05' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A06' AS node_code, 'SPOT' AS node_type, 41.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'A06' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A07' AS node_code, 'SPOT' AS node_type, 46.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'A07' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A08' AS node_code, 'SPOT' AS node_type, 51.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'A08' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A09' AS node_code, 'SPOT' AS node_type, 56.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'A09' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A10' AS node_code, 'SPOT' AS node_type, 61.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'A10' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B01' AS node_code, 'SPOT' AS node_type, 16.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'B01' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B02' AS node_code, 'SPOT' AS node_type, 21.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'B02' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B03' AS node_code, 'SPOT' AS node_type, 26.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'B03' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B04' AS node_code, 'SPOT' AS node_type, 31.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'B04' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B05' AS node_code, 'SPOT' AS node_type, 36.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'B05' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B06' AS node_code, 'SPOT' AS node_type, 41.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'B06' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B07' AS node_code, 'SPOT' AS node_type, 46.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'B07' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B08' AS node_code, 'SPOT' AS node_type, 51.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'B08' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B09' AS node_code, 'SPOT' AS node_type, 56.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'B09' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B10' AS node_code, 'SPOT' AS node_type, 61.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'B10' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C01' AS node_code, 'SPOT' AS node_type, 16.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'C01' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C02' AS node_code, 'SPOT' AS node_type, 21.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'C02' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C03' AS node_code, 'SPOT' AS node_type, 26.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'C03' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C04' AS node_code, 'SPOT' AS node_type, 31.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'C04' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C05' AS node_code, 'SPOT' AS node_type, 36.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'C05' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C06' AS node_code, 'SPOT' AS node_type, 41.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'C06' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C07' AS node_code, 'SPOT' AS node_type, 46.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'C07' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C08' AS node_code, 'SPOT' AS node_type, 51.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'C08' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C09' AS node_code, 'SPOT' AS node_type, 56.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'C09' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C10' AS node_code, 'SPOT' AS node_type, 61.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'C10' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D01' AS node_code, 'SPOT' AS node_type, 16.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'D01' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D02' AS node_code, 'SPOT' AS node_type, 21.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'D02' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D03' AS node_code, 'SPOT' AS node_type, 26.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'D03' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D04' AS node_code, 'SPOT' AS node_type, 31.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'D04' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D05' AS node_code, 'SPOT' AS node_type, 36.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'D05' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D06' AS node_code, 'SPOT' AS node_type, 41.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'D06' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D07' AS node_code, 'SPOT' AS node_type, 46.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'D07' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D08' AS node_code, 'SPOT' AS node_type, 51.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'D08' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D09' AS node_code, 'SPOT' AS node_type, 56.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'D09' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D10' AS node_code, 'SPOT' AS node_type, 61.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' AND s.space_no = 'D10' LIMIT 1) AS space_id, NULL AS label
) v
ON DUPLICATE KEY UPDATE node_type = VALUES(node_type), x = VALUES(x), y = VALUES(y), space_id = VALUES(space_id), label = VALUES(label), deleted = 0, rev = VALUES(rev);

INSERT IGNORE INTO indoor_edge (area_id, from_node_id, to_node_id, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' LIMIT 1), f.id, t.id, @rev, 0 FROM (
SELECT 'a1_left' AS from_code, 'a2_left' AS to_code
UNION ALL SELECT 'a1_right' AS from_code, 'a2_right' AS to_code
UNION ALL SELECT 'entry' AS from_code, 'a1_left' AS to_code
UNION ALL SELECT 'a2_left' AS from_code, 'exit' AS to_code
UNION ALL SELECT 'a1_left' AS from_code, 'a1_0' AS to_code
UNION ALL SELECT 'a1_9' AS from_code, 'a1_right' AS to_code
UNION ALL SELECT 'a2_right' AS from_code, 'a2_9' AS to_code
UNION ALL SELECT 'a2_0' AS from_code, 'a2_left' AS to_code
UNION ALL SELECT 'a1_0' AS from_code, 'a1_1' AS to_code
UNION ALL SELECT 'a2_1' AS from_code, 'a2_0' AS to_code
UNION ALL SELECT 'a1_1' AS from_code, 'a1_2' AS to_code
UNION ALL SELECT 'a2_2' AS from_code, 'a2_1' AS to_code
UNION ALL SELECT 'a1_2' AS from_code, 'a1_3' AS to_code
UNION ALL SELECT 'a2_3' AS from_code, 'a2_2' AS to_code
UNION ALL SELECT 'a1_3' AS from_code, 'a1_4' AS to_code
UNION ALL SELECT 'a2_4' AS from_code, 'a2_3' AS to_code
UNION ALL SELECT 'a1_4' AS from_code, 'a1_5' AS to_code
UNION ALL SELECT 'a2_5' AS from_code, 'a2_4' AS to_code
UNION ALL SELECT 'a1_5' AS from_code, 'a1_6' AS to_code
UNION ALL SELECT 'a2_6' AS from_code, 'a2_5' AS to_code
UNION ALL SELECT 'a1_6' AS from_code, 'a1_7' AS to_code
UNION ALL SELECT 'a2_7' AS from_code, 'a2_6' AS to_code
UNION ALL SELECT 'a1_7' AS from_code, 'a1_8' AS to_code
UNION ALL SELECT 'a2_8' AS from_code, 'a2_7' AS to_code
UNION ALL SELECT 'a1_8' AS from_code, 'a1_9' AS to_code
UNION ALL SELECT 'a2_9' AS from_code, 'a2_8' AS to_code
UNION ALL SELECT 'P_A01' AS from_code, 'a1_0' AS to_code
UNION ALL SELECT 'a1_0' AS from_code, 'P_A01' AS to_code
UNION ALL SELECT 'P_A02' AS from_code, 'a1_1' AS to_code
UNION ALL SELECT 'a1_1' AS from_code, 'P_A02' AS to_code
UNION ALL SELECT 'P_A03' AS from_code, 'a1_2' AS to_code
UNION ALL SELECT 'a1_2' AS from_code, 'P_A03' AS to_code
UNION ALL SELECT 'P_A04' AS from_code, 'a1_3' AS to_code
UNION ALL SELECT 'a1_3' AS from_code, 'P_A04' AS to_code
UNION ALL SELECT 'P_A05' AS from_code, 'a1_4' AS to_code
UNION ALL SELECT 'a1_4' AS from_code, 'P_A05' AS to_code
UNION ALL SELECT 'P_A06' AS from_code, 'a1_5' AS to_code
UNION ALL SELECT 'a1_5' AS from_code, 'P_A06' AS to_code
UNION ALL SELECT 'P_A07' AS from_code, 'a1_6' AS to_code
UNION ALL SELECT 'a1_6' AS from_code, 'P_A07' AS to_code
UNION ALL SELECT 'P_A08' AS from_code, 'a1_7' AS to_code
UNION ALL SELECT 'a1_7' AS from_code, 'P_A08' AS to_code
UNION ALL SELECT 'P_A09' AS from_code, 'a1_8' AS to_code
UNION ALL SELECT 'a1_8' AS from_code, 'P_A09' AS to_code
UNION ALL SELECT 'P_A10' AS from_code, 'a1_9' AS to_code
UNION ALL SELECT 'a1_9' AS from_code, 'P_A10' AS to_code
UNION ALL SELECT 'P_B01' AS from_code, 'a1_0' AS to_code
UNION ALL SELECT 'a1_0' AS from_code, 'P_B01' AS to_code
UNION ALL SELECT 'P_B02' AS from_code, 'a1_1' AS to_code
UNION ALL SELECT 'a1_1' AS from_code, 'P_B02' AS to_code
UNION ALL SELECT 'P_B03' AS from_code, 'a1_2' AS to_code
UNION ALL SELECT 'a1_2' AS from_code, 'P_B03' AS to_code
UNION ALL SELECT 'P_B04' AS from_code, 'a1_3' AS to_code
UNION ALL SELECT 'a1_3' AS from_code, 'P_B04' AS to_code
UNION ALL SELECT 'P_B05' AS from_code, 'a1_4' AS to_code
UNION ALL SELECT 'a1_4' AS from_code, 'P_B05' AS to_code
UNION ALL SELECT 'P_B06' AS from_code, 'a1_5' AS to_code
UNION ALL SELECT 'a1_5' AS from_code, 'P_B06' AS to_code
UNION ALL SELECT 'P_B07' AS from_code, 'a1_6' AS to_code
UNION ALL SELECT 'a1_6' AS from_code, 'P_B07' AS to_code
UNION ALL SELECT 'P_B08' AS from_code, 'a1_7' AS to_code
UNION ALL SELECT 'a1_7' AS from_code, 'P_B08' AS to_code
UNION ALL SELECT 'P_B09' AS from_code, 'a1_8' AS to_code
UNION ALL SELECT 'a1_8' AS from_code, 'P_B09' AS to_code
UNION ALL SELECT 'P_B10' AS from_code, 'a1_9' AS to_code
UNION ALL SELECT 'a1_9' AS from_code, 'P_B10' AS to_code
UNION ALL SELECT 'P_C01' AS from_code, 'a2_0' AS to_code
UNION ALL SELECT 'a2_0' AS from_code, 'P_C01' AS to_code
UNION ALL SELECT 'P_C02' AS from_code, 'a2_1' AS to_code
UNION ALL SELECT 'a2_1' AS from_code, 'P_C02' AS to_code
UNION ALL SELECT 'P_C03' AS from_code, 'a2_2' AS to_code
UNION ALL SELECT 'a2_2' AS from_code, 'P_C03' AS to_code
UNION ALL SELECT 'P_C04' AS from_code, 'a2_3' AS to_code
UNION ALL SELECT 'a2_3' AS from_code, 'P_C04' AS to_code
UNION ALL SELECT 'P_C05' AS from_code, 'a2_4' AS to_code
UNION ALL SELECT 'a2_4' AS from_code, 'P_C05' AS to_code
UNION ALL SELECT 'P_C06' AS from_code, 'a2_5' AS to_code
UNION ALL SELECT 'a2_5' AS from_code, 'P_C06' AS to_code
UNION ALL SELECT 'P_C07' AS from_code, 'a2_6' AS to_code
UNION ALL SELECT 'a2_6' AS from_code, 'P_C07' AS to_code
UNION ALL SELECT 'P_C08' AS from_code, 'a2_7' AS to_code
UNION ALL SELECT 'a2_7' AS from_code, 'P_C08' AS to_code
UNION ALL SELECT 'P_C09' AS from_code, 'a2_8' AS to_code
UNION ALL SELECT 'a2_8' AS from_code, 'P_C09' AS to_code
UNION ALL SELECT 'P_C10' AS from_code, 'a2_9' AS to_code
UNION ALL SELECT 'a2_9' AS from_code, 'P_C10' AS to_code
UNION ALL SELECT 'P_D01' AS from_code, 'a2_0' AS to_code
UNION ALL SELECT 'a2_0' AS from_code, 'P_D01' AS to_code
UNION ALL SELECT 'P_D02' AS from_code, 'a2_1' AS to_code
UNION ALL SELECT 'a2_1' AS from_code, 'P_D02' AS to_code
UNION ALL SELECT 'P_D03' AS from_code, 'a2_2' AS to_code
UNION ALL SELECT 'a2_2' AS from_code, 'P_D03' AS to_code
UNION ALL SELECT 'P_D04' AS from_code, 'a2_3' AS to_code
UNION ALL SELECT 'a2_3' AS from_code, 'P_D04' AS to_code
UNION ALL SELECT 'P_D05' AS from_code, 'a2_4' AS to_code
UNION ALL SELECT 'a2_4' AS from_code, 'P_D05' AS to_code
UNION ALL SELECT 'P_D06' AS from_code, 'a2_5' AS to_code
UNION ALL SELECT 'a2_5' AS from_code, 'P_D06' AS to_code
UNION ALL SELECT 'P_D07' AS from_code, 'a2_6' AS to_code
UNION ALL SELECT 'a2_6' AS from_code, 'P_D07' AS to_code
UNION ALL SELECT 'P_D08' AS from_code, 'a2_7' AS to_code
UNION ALL SELECT 'a2_7' AS from_code, 'P_D08' AS to_code
UNION ALL SELECT 'P_D09' AS from_code, 'a2_8' AS to_code
UNION ALL SELECT 'a2_8' AS from_code, 'P_D09' AS to_code
UNION ALL SELECT 'P_D10' AS from_code, 'a2_9' AS to_code
UNION ALL SELECT 'a2_9' AS from_code, 'P_D10' AS to_code
) v JOIN indoor_node f ON f.area_id = (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' LIMIT 1) AND f.node_code = v.from_code
JOIN indoor_node t ON t.area_id = (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' LIMIT 1) AND t.node_code = v.to_code;

INSERT INTO indoor_landmark (area_id, type, x, y, width, height, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' LIMIT 1), 'PILLAR', v.x, v.y, v.w, v.h, @rev, 0 FROM (
SELECT 20 AS x, 26 AS y, 1.6 AS w, 1.6 AS h
UNION ALL SELECT 34 AS x, 26 AS y, 1.6 AS w, 1.6 AS h
UNION ALL SELECT 62 AS x, 26 AS y, 1.6 AS w, 1.6 AS h
UNION ALL SELECT 16 AS x, 1.2 AS y, 1.2 AS w, 1.2 AS h
UNION ALL SELECT 61.6 AS x, 1.2 AS y, 1.2 AS w, 1.2 AS h
) v WHERE NOT EXISTS (SELECT 1 FROM indoor_landmark where area_id = (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' LIMIT 1) AND type = 'PILLAR');

INSERT INTO indoor_landmark (area_id, type, x, y, label, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' LIMIT 1), v.type, v.x, v.y, v.label, @rev, 0 FROM (
SELECT 'ENTRANCE' AS type, 1 AS x, 13 AS y, '入口' AS label
UNION ALL SELECT 'EXIT' AS type, 1 AS x, 39 AS y, '出口' AS label
UNION ALL SELECT 'ELEVATOR' AS type, 46.74 AS x, 26 AS y, '电梯厅' AS label
UNION ALL SELECT 'STAIRS' AS type, 24.74 AS x, 26 AS y, '楼梯' AS label
) v WHERE NOT EXISTS (SELECT 1 FROM indoor_landmark where area_id = (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' LIMIT 1) AND type IN ('ENTRANCE','EXIT','ELEVATOR','STAIRS'));

INSERT INTO beacon (area_id, uuid, major, minor, x, y, tx_power, status, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B2' LIMIT 1), v.uuid, v.major, v.minor, v.x, v.y, -59, 'ACTIVE', @rev, 0 FROM (
SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2000 AS minor, 6 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2001 AS minor, 18 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2002 AS minor, 30 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2003 AS minor, 42 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2004 AS minor, 54 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2005 AS minor, 66 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2006 AS minor, 6 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2007 AS minor, 18 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2008 AS minor, 30 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2009 AS minor, 42 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2010 AS minor, 54 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2011 AS minor, 66 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2012 AS minor, 6 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2013 AS minor, 18 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2014 AS minor, 30 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2015 AS minor, 42 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2016 AS minor, 54 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2017 AS minor, 66 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2018 AS minor, 6 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2019 AS minor, 18 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2020 AS minor, 30 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2021 AS minor, 42 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2022 AS minor, 54 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 2023 AS minor, 66 AS x, 42 AS y
) v
ON DUPLICATE KEY UPDATE area_id = VALUES(area_id), x = VALUES(x), y = VALUES(y), deleted = 0, rev = VALUES(rev);

-- huigu B3
INSERT INTO parking_area (lot_id, area_name, area_code, floor_no, sort, remark, plan_width_px, plan_height_px, meters_per_px, entry_node_code, exit_node_code, nav_status, rev, deleted)
SELECT l.id, 'B3 层', 'B3', 'B3', 3, '室内导航楼层', 1432, 1080, 0.05, 'entry', 'exit', 'PUBLISHED', @rev, 0
FROM parking_lot l WHERE l.lot_code = 'huigu'
  AND NOT EXISTS (SELECT 1 FROM parking_area a WHERE a.lot_id = l.id AND a.area_code = 'B3');
UPDATE parking_area a JOIN parking_lot l ON a.lot_id = l.id SET a.plan_width_px = 1432, a.plan_height_px = 1080, a.meters_per_px = 0.05, a.entry_node_code = 'entry', a.exit_node_code = 'exit', a.nav_status = 'PUBLISHED', a.rev = @rev WHERE l.lot_code = 'huigu' AND a.area_code = 'B3';

INSERT INTO parking_space (lot_id, area_id, space_no, space_type, status, x_coordinate, y_coordinate, width, height, near_elevator, position_desc, node_code, rev, deleted)
SELECT l.id, (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' LIMIT 1), v.space_no, v.space_type, 'FREE', v.x, v.y, v.w, v.h, v.near_elevator, v.position_desc, v.node_code, @rev, 0
FROM parking_lot l JOIN (
SELECT 'A01' AS space_no, 'STANDARD' AS space_type, 14 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_A01' AS node_code
UNION ALL SELECT 'A02' AS space_no, 'STANDARD' AS space_type, 19 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_A02' AS node_code
UNION ALL SELECT 'A03' AS space_no, 'STANDARD' AS space_type, 24 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_A03' AS node_code
UNION ALL SELECT 'A04' AS space_no, 'STANDARD' AS space_type, 29 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_A04' AS node_code
UNION ALL SELECT 'A05' AS space_no, 'STANDARD' AS space_type, 34 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_A05' AS node_code
UNION ALL SELECT 'A06' AS space_no, 'STANDARD' AS space_type, 39 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_A06' AS node_code
UNION ALL SELECT 'A07' AS space_no, 'CHARGING' AS space_type, 44 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_A07' AS node_code
UNION ALL SELECT 'A08' AS space_no, 'STANDARD' AS space_type, 49 AS x, 3 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_A08' AS node_code
UNION ALL SELECT 'A09' AS space_no, 'STANDARD' AS space_type, 54 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_A09' AS node_code
UNION ALL SELECT 'A10' AS space_no, 'STANDARD' AS space_type, 59 AS x, 3 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_A10' AS node_code
UNION ALL SELECT 'B01' AS space_no, 'STANDARD' AS space_type, 14 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_B01' AS node_code
UNION ALL SELECT 'B02' AS space_no, 'STANDARD' AS space_type, 19 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_B02' AS node_code
UNION ALL SELECT 'B03' AS space_no, 'STANDARD' AS space_type, 24 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_B03' AS node_code
UNION ALL SELECT 'B04' AS space_no, 'CHARGING' AS space_type, 29 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_B04' AS node_code
UNION ALL SELECT 'B05' AS space_no, 'STANDARD' AS space_type, 34 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_B05' AS node_code
UNION ALL SELECT 'B06' AS space_no, 'STANDARD' AS space_type, 39 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_B06' AS node_code
UNION ALL SELECT 'B07' AS space_no, 'STANDARD' AS space_type, 44 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_B07' AS node_code
UNION ALL SELECT 'B08' AS space_no, 'STANDARD' AS space_type, 49 AS x, 16 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_B08' AS node_code
UNION ALL SELECT 'B09' AS space_no, 'STANDARD' AS space_type, 54 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_B09' AS node_code
UNION ALL SELECT 'B10' AS space_no, 'STANDARD' AS space_type, 59 AS x, 16 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_B10' AS node_code
UNION ALL SELECT 'C01' AS space_no, 'CHARGING' AS space_type, 14 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_C01' AS node_code
UNION ALL SELECT 'C02' AS space_no, 'STANDARD' AS space_type, 19 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_C02' AS node_code
UNION ALL SELECT 'C03' AS space_no, 'STANDARD' AS space_type, 24 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_C03' AS node_code
UNION ALL SELECT 'C04' AS space_no, 'STANDARD' AS space_type, 29 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_C04' AS node_code
UNION ALL SELECT 'C05' AS space_no, 'STANDARD' AS space_type, 34 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_C05' AS node_code
UNION ALL SELECT 'C06' AS space_no, 'STANDARD' AS space_type, 39 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_C06' AS node_code
UNION ALL SELECT 'C07' AS space_no, 'STANDARD' AS space_type, 44 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_C07' AS node_code
UNION ALL SELECT 'C08' AS space_no, 'CHARGING' AS space_type, 49 AS x, 29 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_C08' AS node_code
UNION ALL SELECT 'C09' AS space_no, 'STANDARD' AS space_type, 54 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_C09' AS node_code
UNION ALL SELECT 'C10' AS space_no, 'STANDARD' AS space_type, 59 AS x, 29 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_C10' AS node_code
UNION ALL SELECT 'D01' AS space_no, 'STANDARD' AS space_type, 14 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_D01' AS node_code
UNION ALL SELECT 'D02' AS space_no, 'STANDARD' AS space_type, 19 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近入口坡道' AS position_desc, 'P_D02' AS node_code
UNION ALL SELECT 'D03' AS space_no, 'STANDARD' AS space_type, 24 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_D03' AS node_code
UNION ALL SELECT 'D04' AS space_no, 'STANDARD' AS space_type, 29 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_D04' AS node_code
UNION ALL SELECT 'D05' AS space_no, 'CHARGING' AS space_type, 34 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_D05' AS node_code
UNION ALL SELECT 'D06' AS space_no, 'STANDARD' AS space_type, 39 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 1 分钟' AS position_desc, 'P_D06' AS node_code
UNION ALL SELECT 'D07' AS space_no, 'STANDARD' AS space_type, 44 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_D07' AS node_code
UNION ALL SELECT 'D08' AS space_no, 'STANDARD' AS space_type, 49 AS x, 42 AS y, 4.6 AS w, 7 AS h, 1 AS near_elevator, '靠近电梯厅，步行至电梯约 2 分钟' AS position_desc, 'P_D08' AS node_code
UNION ALL SELECT 'D09' AS space_no, 'STANDARD' AS space_type, 54 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_D09' AS node_code
UNION ALL SELECT 'D10' AS space_no, 'STANDARD' AS space_type, 59 AS x, 42 AS y, 4.6 AS w, 7 AS h, 0 AS near_elevator, '靠近出口方向' AS position_desc, 'P_D10' AS node_code
) v WHERE l.lot_code = 'huigu'
ON DUPLICATE KEY UPDATE x_coordinate = VALUES(x_coordinate), y_coordinate = VALUES(y_coordinate), width = VALUES(width), height = VALUES(height), near_elevator = VALUES(near_elevator), position_desc = VALUES(position_desc), node_code = VALUES(node_code), rev = VALUES(rev);

INSERT INTO indoor_node (area_id, node_code, node_type, x, y, space_id, label, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' LIMIT 1), v.node_code, v.node_type, v.x, v.y, v.space_id, v.label, @rev, 0 FROM (
SELECT 'a1_left' AS node_code, 'CORRIDOR' AS node_type, 8 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_left' AS node_code, 'CORRIDOR' AS node_type, 8 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_right' AS node_code, 'CORRIDOR' AS node_type, 67.6 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_right' AS node_code, 'CORRIDOR' AS node_type, 67.6 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'entry' AS node_code, 'ENTRANCE' AS node_type, 1 AS x, 13 AS y, NULL AS space_id, '入口' AS label
UNION ALL SELECT 'exit' AS node_code, 'EXIT' AS node_type, 1 AS x, 39 AS y, NULL AS space_id, '出口' AS label
UNION ALL SELECT 'a1_0' AS node_code, 'CORRIDOR' AS node_type, 16.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_0' AS node_code, 'CORRIDOR' AS node_type, 16.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_1' AS node_code, 'CORRIDOR' AS node_type, 21.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_1' AS node_code, 'CORRIDOR' AS node_type, 21.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_2' AS node_code, 'CORRIDOR' AS node_type, 26.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_2' AS node_code, 'CORRIDOR' AS node_type, 26.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_3' AS node_code, 'CORRIDOR' AS node_type, 31.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_3' AS node_code, 'CORRIDOR' AS node_type, 31.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_4' AS node_code, 'CORRIDOR' AS node_type, 36.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_4' AS node_code, 'CORRIDOR' AS node_type, 36.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_5' AS node_code, 'CORRIDOR' AS node_type, 41.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_5' AS node_code, 'CORRIDOR' AS node_type, 41.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_6' AS node_code, 'CORRIDOR' AS node_type, 46.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_6' AS node_code, 'CORRIDOR' AS node_type, 46.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_7' AS node_code, 'CORRIDOR' AS node_type, 51.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_7' AS node_code, 'CORRIDOR' AS node_type, 51.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_8' AS node_code, 'CORRIDOR' AS node_type, 56.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_8' AS node_code, 'CORRIDOR' AS node_type, 56.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a1_9' AS node_code, 'CORRIDOR' AS node_type, 61.3 AS x, 13 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'a2_9' AS node_code, 'CORRIDOR' AS node_type, 61.3 AS x, 39 AS y, NULL AS space_id, NULL AS label
UNION ALL SELECT 'P_A01' AS node_code, 'SPOT' AS node_type, 16.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'A01' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A02' AS node_code, 'SPOT' AS node_type, 21.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'A02' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A03' AS node_code, 'SPOT' AS node_type, 26.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'A03' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A04' AS node_code, 'SPOT' AS node_type, 31.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'A04' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A05' AS node_code, 'SPOT' AS node_type, 36.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'A05' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A06' AS node_code, 'SPOT' AS node_type, 41.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'A06' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A07' AS node_code, 'SPOT' AS node_type, 46.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'A07' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A08' AS node_code, 'SPOT' AS node_type, 51.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'A08' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A09' AS node_code, 'SPOT' AS node_type, 56.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'A09' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_A10' AS node_code, 'SPOT' AS node_type, 61.3 AS x, 10.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'A10' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B01' AS node_code, 'SPOT' AS node_type, 16.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'B01' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B02' AS node_code, 'SPOT' AS node_type, 21.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'B02' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B03' AS node_code, 'SPOT' AS node_type, 26.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'B03' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B04' AS node_code, 'SPOT' AS node_type, 31.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'B04' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B05' AS node_code, 'SPOT' AS node_type, 36.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'B05' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B06' AS node_code, 'SPOT' AS node_type, 41.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'B06' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B07' AS node_code, 'SPOT' AS node_type, 46.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'B07' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B08' AS node_code, 'SPOT' AS node_type, 51.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'B08' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B09' AS node_code, 'SPOT' AS node_type, 56.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'B09' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_B10' AS node_code, 'SPOT' AS node_type, 61.3 AS x, 23.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'B10' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C01' AS node_code, 'SPOT' AS node_type, 16.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'C01' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C02' AS node_code, 'SPOT' AS node_type, 21.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'C02' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C03' AS node_code, 'SPOT' AS node_type, 26.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'C03' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C04' AS node_code, 'SPOT' AS node_type, 31.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'C04' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C05' AS node_code, 'SPOT' AS node_type, 36.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'C05' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C06' AS node_code, 'SPOT' AS node_type, 41.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'C06' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C07' AS node_code, 'SPOT' AS node_type, 46.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'C07' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C08' AS node_code, 'SPOT' AS node_type, 51.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'C08' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C09' AS node_code, 'SPOT' AS node_type, 56.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'C09' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_C10' AS node_code, 'SPOT' AS node_type, 61.3 AS x, 36.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'C10' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D01' AS node_code, 'SPOT' AS node_type, 16.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'D01' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D02' AS node_code, 'SPOT' AS node_type, 21.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'D02' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D03' AS node_code, 'SPOT' AS node_type, 26.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'D03' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D04' AS node_code, 'SPOT' AS node_type, 31.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'D04' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D05' AS node_code, 'SPOT' AS node_type, 36.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'D05' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D06' AS node_code, 'SPOT' AS node_type, 41.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'D06' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D07' AS node_code, 'SPOT' AS node_type, 46.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'D07' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D08' AS node_code, 'SPOT' AS node_type, 51.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'D08' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D09' AS node_code, 'SPOT' AS node_type, 56.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'D09' LIMIT 1) AS space_id, NULL AS label
UNION ALL SELECT 'P_D10' AS node_code, 'SPOT' AS node_type, 61.3 AS x, 49.2 AS y, (SELECT s.id FROM parking_space s JOIN parking_area a ON s.area_id = a.id JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' AND s.space_no = 'D10' LIMIT 1) AS space_id, NULL AS label
) v
ON DUPLICATE KEY UPDATE node_type = VALUES(node_type), x = VALUES(x), y = VALUES(y), space_id = VALUES(space_id), label = VALUES(label), deleted = 0, rev = VALUES(rev);

INSERT IGNORE INTO indoor_edge (area_id, from_node_id, to_node_id, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' LIMIT 1), f.id, t.id, @rev, 0 FROM (
SELECT 'a1_left' AS from_code, 'a2_left' AS to_code
UNION ALL SELECT 'a1_right' AS from_code, 'a2_right' AS to_code
UNION ALL SELECT 'entry' AS from_code, 'a1_left' AS to_code
UNION ALL SELECT 'a2_left' AS from_code, 'exit' AS to_code
UNION ALL SELECT 'a1_left' AS from_code, 'a1_0' AS to_code
UNION ALL SELECT 'a1_9' AS from_code, 'a1_right' AS to_code
UNION ALL SELECT 'a2_right' AS from_code, 'a2_9' AS to_code
UNION ALL SELECT 'a2_0' AS from_code, 'a2_left' AS to_code
UNION ALL SELECT 'a1_0' AS from_code, 'a1_1' AS to_code
UNION ALL SELECT 'a2_1' AS from_code, 'a2_0' AS to_code
UNION ALL SELECT 'a1_1' AS from_code, 'a1_2' AS to_code
UNION ALL SELECT 'a2_2' AS from_code, 'a2_1' AS to_code
UNION ALL SELECT 'a1_2' AS from_code, 'a1_3' AS to_code
UNION ALL SELECT 'a2_3' AS from_code, 'a2_2' AS to_code
UNION ALL SELECT 'a1_3' AS from_code, 'a1_4' AS to_code
UNION ALL SELECT 'a2_4' AS from_code, 'a2_3' AS to_code
UNION ALL SELECT 'a1_4' AS from_code, 'a1_5' AS to_code
UNION ALL SELECT 'a2_5' AS from_code, 'a2_4' AS to_code
UNION ALL SELECT 'a1_5' AS from_code, 'a1_6' AS to_code
UNION ALL SELECT 'a2_6' AS from_code, 'a2_5' AS to_code
UNION ALL SELECT 'a1_6' AS from_code, 'a1_7' AS to_code
UNION ALL SELECT 'a2_7' AS from_code, 'a2_6' AS to_code
UNION ALL SELECT 'a1_7' AS from_code, 'a1_8' AS to_code
UNION ALL SELECT 'a2_8' AS from_code, 'a2_7' AS to_code
UNION ALL SELECT 'a1_8' AS from_code, 'a1_9' AS to_code
UNION ALL SELECT 'a2_9' AS from_code, 'a2_8' AS to_code
UNION ALL SELECT 'P_A01' AS from_code, 'a1_0' AS to_code
UNION ALL SELECT 'a1_0' AS from_code, 'P_A01' AS to_code
UNION ALL SELECT 'P_A02' AS from_code, 'a1_1' AS to_code
UNION ALL SELECT 'a1_1' AS from_code, 'P_A02' AS to_code
UNION ALL SELECT 'P_A03' AS from_code, 'a1_2' AS to_code
UNION ALL SELECT 'a1_2' AS from_code, 'P_A03' AS to_code
UNION ALL SELECT 'P_A04' AS from_code, 'a1_3' AS to_code
UNION ALL SELECT 'a1_3' AS from_code, 'P_A04' AS to_code
UNION ALL SELECT 'P_A05' AS from_code, 'a1_4' AS to_code
UNION ALL SELECT 'a1_4' AS from_code, 'P_A05' AS to_code
UNION ALL SELECT 'P_A06' AS from_code, 'a1_5' AS to_code
UNION ALL SELECT 'a1_5' AS from_code, 'P_A06' AS to_code
UNION ALL SELECT 'P_A07' AS from_code, 'a1_6' AS to_code
UNION ALL SELECT 'a1_6' AS from_code, 'P_A07' AS to_code
UNION ALL SELECT 'P_A08' AS from_code, 'a1_7' AS to_code
UNION ALL SELECT 'a1_7' AS from_code, 'P_A08' AS to_code
UNION ALL SELECT 'P_A09' AS from_code, 'a1_8' AS to_code
UNION ALL SELECT 'a1_8' AS from_code, 'P_A09' AS to_code
UNION ALL SELECT 'P_A10' AS from_code, 'a1_9' AS to_code
UNION ALL SELECT 'a1_9' AS from_code, 'P_A10' AS to_code
UNION ALL SELECT 'P_B01' AS from_code, 'a1_0' AS to_code
UNION ALL SELECT 'a1_0' AS from_code, 'P_B01' AS to_code
UNION ALL SELECT 'P_B02' AS from_code, 'a1_1' AS to_code
UNION ALL SELECT 'a1_1' AS from_code, 'P_B02' AS to_code
UNION ALL SELECT 'P_B03' AS from_code, 'a1_2' AS to_code
UNION ALL SELECT 'a1_2' AS from_code, 'P_B03' AS to_code
UNION ALL SELECT 'P_B04' AS from_code, 'a1_3' AS to_code
UNION ALL SELECT 'a1_3' AS from_code, 'P_B04' AS to_code
UNION ALL SELECT 'P_B05' AS from_code, 'a1_4' AS to_code
UNION ALL SELECT 'a1_4' AS from_code, 'P_B05' AS to_code
UNION ALL SELECT 'P_B06' AS from_code, 'a1_5' AS to_code
UNION ALL SELECT 'a1_5' AS from_code, 'P_B06' AS to_code
UNION ALL SELECT 'P_B07' AS from_code, 'a1_6' AS to_code
UNION ALL SELECT 'a1_6' AS from_code, 'P_B07' AS to_code
UNION ALL SELECT 'P_B08' AS from_code, 'a1_7' AS to_code
UNION ALL SELECT 'a1_7' AS from_code, 'P_B08' AS to_code
UNION ALL SELECT 'P_B09' AS from_code, 'a1_8' AS to_code
UNION ALL SELECT 'a1_8' AS from_code, 'P_B09' AS to_code
UNION ALL SELECT 'P_B10' AS from_code, 'a1_9' AS to_code
UNION ALL SELECT 'a1_9' AS from_code, 'P_B10' AS to_code
UNION ALL SELECT 'P_C01' AS from_code, 'a2_0' AS to_code
UNION ALL SELECT 'a2_0' AS from_code, 'P_C01' AS to_code
UNION ALL SELECT 'P_C02' AS from_code, 'a2_1' AS to_code
UNION ALL SELECT 'a2_1' AS from_code, 'P_C02' AS to_code
UNION ALL SELECT 'P_C03' AS from_code, 'a2_2' AS to_code
UNION ALL SELECT 'a2_2' AS from_code, 'P_C03' AS to_code
UNION ALL SELECT 'P_C04' AS from_code, 'a2_3' AS to_code
UNION ALL SELECT 'a2_3' AS from_code, 'P_C04' AS to_code
UNION ALL SELECT 'P_C05' AS from_code, 'a2_4' AS to_code
UNION ALL SELECT 'a2_4' AS from_code, 'P_C05' AS to_code
UNION ALL SELECT 'P_C06' AS from_code, 'a2_5' AS to_code
UNION ALL SELECT 'a2_5' AS from_code, 'P_C06' AS to_code
UNION ALL SELECT 'P_C07' AS from_code, 'a2_6' AS to_code
UNION ALL SELECT 'a2_6' AS from_code, 'P_C07' AS to_code
UNION ALL SELECT 'P_C08' AS from_code, 'a2_7' AS to_code
UNION ALL SELECT 'a2_7' AS from_code, 'P_C08' AS to_code
UNION ALL SELECT 'P_C09' AS from_code, 'a2_8' AS to_code
UNION ALL SELECT 'a2_8' AS from_code, 'P_C09' AS to_code
UNION ALL SELECT 'P_C10' AS from_code, 'a2_9' AS to_code
UNION ALL SELECT 'a2_9' AS from_code, 'P_C10' AS to_code
UNION ALL SELECT 'P_D01' AS from_code, 'a2_0' AS to_code
UNION ALL SELECT 'a2_0' AS from_code, 'P_D01' AS to_code
UNION ALL SELECT 'P_D02' AS from_code, 'a2_1' AS to_code
UNION ALL SELECT 'a2_1' AS from_code, 'P_D02' AS to_code
UNION ALL SELECT 'P_D03' AS from_code, 'a2_2' AS to_code
UNION ALL SELECT 'a2_2' AS from_code, 'P_D03' AS to_code
UNION ALL SELECT 'P_D04' AS from_code, 'a2_3' AS to_code
UNION ALL SELECT 'a2_3' AS from_code, 'P_D04' AS to_code
UNION ALL SELECT 'P_D05' AS from_code, 'a2_4' AS to_code
UNION ALL SELECT 'a2_4' AS from_code, 'P_D05' AS to_code
UNION ALL SELECT 'P_D06' AS from_code, 'a2_5' AS to_code
UNION ALL SELECT 'a2_5' AS from_code, 'P_D06' AS to_code
UNION ALL SELECT 'P_D07' AS from_code, 'a2_6' AS to_code
UNION ALL SELECT 'a2_6' AS from_code, 'P_D07' AS to_code
UNION ALL SELECT 'P_D08' AS from_code, 'a2_7' AS to_code
UNION ALL SELECT 'a2_7' AS from_code, 'P_D08' AS to_code
UNION ALL SELECT 'P_D09' AS from_code, 'a2_8' AS to_code
UNION ALL SELECT 'a2_8' AS from_code, 'P_D09' AS to_code
UNION ALL SELECT 'P_D10' AS from_code, 'a2_9' AS to_code
UNION ALL SELECT 'a2_9' AS from_code, 'P_D10' AS to_code
) v JOIN indoor_node f ON f.area_id = (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' LIMIT 1) AND f.node_code = v.from_code
JOIN indoor_node t ON t.area_id = (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' LIMIT 1) AND t.node_code = v.to_code;

INSERT INTO indoor_landmark (area_id, type, x, y, width, height, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' LIMIT 1), 'PILLAR', v.x, v.y, v.w, v.h, @rev, 0 FROM (
SELECT 20 AS x, 26 AS y, 1.6 AS w, 1.6 AS h
UNION ALL SELECT 48 AS x, 26 AS y, 1.6 AS w, 1.6 AS h
UNION ALL SELECT 62 AS x, 26 AS y, 1.6 AS w, 1.6 AS h
UNION ALL SELECT 16 AS x, 1.2 AS y, 1.2 AS w, 1.2 AS h
UNION ALL SELECT 61.6 AS x, 1.2 AS y, 1.2 AS w, 1.2 AS h
) v WHERE NOT EXISTS (SELECT 1 FROM indoor_landmark where area_id = (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' LIMIT 1) AND type = 'PILLAR');

INSERT INTO indoor_landmark (area_id, type, x, y, label, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' LIMIT 1), v.type, v.x, v.y, v.label, @rev, 0 FROM (
SELECT 'ENTRANCE' AS type, 1 AS x, 13 AS y, '入口' AS label
UNION ALL SELECT 'EXIT' AS type, 1 AS x, 39 AS y, '出口' AS label
UNION ALL SELECT 'ELEVATOR' AS type, 36.61 AS x, 26 AS y, '电梯厅' AS label
UNION ALL SELECT 'STAIRS' AS type, 14.61 AS x, 26 AS y, '楼梯' AS label
) v WHERE NOT EXISTS (SELECT 1 FROM indoor_landmark where area_id = (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' LIMIT 1) AND type IN ('ENTRANCE','EXIT','ELEVATOR','STAIRS'));

INSERT INTO beacon (area_id, uuid, major, minor, x, y, tx_power, status, rev, deleted)
SELECT (SELECT a.id FROM parking_area a JOIN parking_lot l ON a.lot_id = l.id WHERE l.lot_code = 'huigu' AND a.area_code = 'B3' LIMIT 1), v.uuid, v.major, v.minor, v.x, v.y, -59, 'ACTIVE', @rev, 0 FROM (
SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3000 AS minor, 6 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3001 AS minor, 18 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3002 AS minor, 30 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3003 AS minor, 42 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3004 AS minor, 54 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3005 AS minor, 66 AS x, 6 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3006 AS minor, 6 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3007 AS minor, 18 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3008 AS minor, 30 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3009 AS minor, 42 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3010 AS minor, 54 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3011 AS minor, 66 AS x, 18 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3012 AS minor, 6 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3013 AS minor, 18 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3014 AS minor, 30 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3015 AS minor, 42 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3016 AS minor, 54 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3017 AS minor, 66 AS x, 30 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3018 AS minor, 6 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3019 AS minor, 18 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3020 AS minor, 30 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3021 AS minor, 42 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3022 AS minor, 54 AS x, 42 AS y
UNION ALL SELECT 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825' AS uuid, 21226 AS major, 3023 AS minor, 66 AS x, 42 AS y
) v
ON DUPLICATE KEY UPDATE area_id = VALUES(area_id), x = VALUES(x), y = VALUES(y), deleted = 0, rev = VALUES(rev);

-- 完成：可在管理端逐条编辑/删除上述几何；删除后重启不会再自动生成
