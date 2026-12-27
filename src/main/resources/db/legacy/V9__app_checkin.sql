-- =====================================================================
-- V9 App 确认入场：到达车位后由车主确认，生成进出记录与停车订单
-- 适用：已执行过 data.sql 的存量库
-- 幂等：可重复执行，已存在的列会自动跳过
-- =====================================================================
USE parking_lot;

-- 确认入场生成的进出记录
SET @col_exists := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'space_reservation' AND COLUMN_NAME = 'entry_record_id');
SET @ddl := IF(@col_exists = 0,
    'ALTER TABLE space_reservation ADD COLUMN entry_record_id BIGINT DEFAULT NULL COMMENT ''确认入场生成的进出记录'' AFTER arrived_at',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 确认入场时登记的车牌
SET @col_exists := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'space_reservation' AND COLUMN_NAME = 'entry_plate_no');
SET @ddl := IF(@col_exists = 0,
    'ALTER TABLE space_reservation ADD COLUMN entry_plate_no VARCHAR(16) DEFAULT NULL COMMENT ''确认入场车牌'' AFTER entry_record_id',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 确认入场时间
SET @col_exists := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'space_reservation' AND COLUMN_NAME = 'entry_time');
SET @ddl := IF(@col_exists = 0,
    'ALTER TABLE space_reservation ADD COLUMN entry_time DATETIME DEFAULT NULL COMMENT ''确认入场时间'' AFTER entry_plate_no',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
