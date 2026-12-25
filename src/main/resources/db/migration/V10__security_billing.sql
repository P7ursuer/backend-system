-- ---------------------------------------------------------------------
-- V10：安全与计费修复
-- 1) 车主车牌绑定表：缴费查询与支付需要校验车牌归属
-- 2) 支付流水号唯一索引：支付回调按渠道流水号幂等
-- ---------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS app_user_vehicle (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT      NOT NULL COMMENT '车主账号',
    plate_no    VARCHAR(16) NOT NULL COMMENT '绑定车牌',
    is_default  TINYINT     NOT NULL DEFAULT 0 COMMENT '是否默认车牌 0否 1是',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_plate_no (plate_no),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB COMMENT='车主绑定车牌';

-- 历史流水中存在空流水号时会被唯一索引忽略，非空重复时需要先清理重复数据
ALTER TABLE payment_record ADD UNIQUE KEY uk_transaction_no (transaction_no);
