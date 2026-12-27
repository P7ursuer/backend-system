-- =====================================================================
-- V4 移动端账号密码注册
-- 适用：已执行过 schema.sql / upgrade_mobile.sql 的存量库
-- 幂等：可重复执行，已存在的列/索引会自动跳过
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

DROP PROCEDURE IF EXISTS add_index_if_missing;
DELIMITER $$
CREATE PROCEDURE add_index_if_missing(
    IN p_table VARCHAR(64),
    IN p_index VARCHAR(64),
    IN p_definition VARCHAR(512)
)
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = p_table AND INDEX_NAME = p_index
    ) THEN
        SET @ddl = CONCAT('ALTER TABLE `', p_table, '` ADD ', p_definition);
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

-- 登录账号与密码
CALL add_column_if_missing('app_user', 'username', 'VARCHAR(32) DEFAULT NULL COMMENT ''登录账号（账号密码注册）'' AFTER id');
CALL add_column_if_missing('app_user', 'password', 'VARCHAR(100) DEFAULT NULL COMMENT ''密码（BCrypt 哈希）'' AFTER username');

-- 短信登录用户没有手机号之外的信息，放开非空约束；MySQL 唯一索引允许多个 NULL
ALTER TABLE app_user MODIFY COLUMN phone VARCHAR(16) DEFAULT NULL COMMENT '手机号（短信登录用户）';

-- 账号唯一
CALL add_index_if_missing('app_user', 'uk_username', 'UNIQUE KEY uk_username (username)');

DROP PROCEDURE IF EXISTS add_column_if_missing;
DROP PROCEDURE IF EXISTS add_index_if_missing;
