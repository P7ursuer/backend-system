-- =====================================================================
-- 停车场导航停车后台管理系统 - 数据库结构 (MySQL 8.x)
-- 字符集 utf8mb4，引擎 InnoDB
-- =====================================================================


-- ---------------------------------------------------------------------
-- 1. 系统管理 (SSM)
-- ---------------------------------------------------------------------

-- 管理员账号
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(64)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(128) NOT NULL COMMENT '密码(BCrypt)',
    real_name   VARCHAR(64)  DEFAULT NULL COMMENT '姓名',
    phone       VARCHAR(32)  DEFAULT NULL COMMENT '手机号',
    email       VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
    avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像',
    status      TINYINT      NOT NULL DEFAULT 0 COMMENT '状态 0正常 1停用',
    remark      VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_by   VARCHAR(64)  DEFAULT NULL COMMENT '创建人',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB COMMENT='管理员账号';

-- 角色
CREATE TABLE sys_role (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    role_name   VARCHAR(64)  NOT NULL COMMENT '角色名称',
    role_key    VARCHAR(64)  NOT NULL COMMENT '角色标识',
    sort        INT          DEFAULT 0 COMMENT '排序',
    status      TINYINT      NOT NULL DEFAULT 0 COMMENT '状态 0正常 1停用',
    data_scope  TINYINT      NOT NULL DEFAULT 1 COMMENT '数据权限 1全部 2本停车场 3仅本人',
    remark      VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_key (role_key)
) ENGINE=InnoDB COMMENT='角色';

-- 用户-角色
CREATE TABLE sys_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id)
) ENGINE=InnoDB COMMENT='用户-角色关联';

-- 用户-停车场（数据权限，未绑定视为全部车场可见）
CREATE TABLE sys_user_lot (
    user_id BIGINT NOT NULL COMMENT '管理员账号',
    lot_id  BIGINT NOT NULL COMMENT '停车场',
    PRIMARY KEY (user_id, lot_id)
) ENGINE=InnoDB COMMENT='管理员车场数据权限';

-- 菜单/权限
CREATE TABLE sys_menu (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    parent_id   BIGINT       NOT NULL DEFAULT 0 COMMENT '父级ID',
    menu_name   VARCHAR(64)  NOT NULL COMMENT '名称',
    menu_type   CHAR(1)      NOT NULL COMMENT '类型 M目录 C菜单 F按钮',
    path        VARCHAR(255) DEFAULT NULL COMMENT '路由/接口路径',
    component   VARCHAR(255) DEFAULT NULL COMMENT '前端组件',
    perms       VARCHAR(128) DEFAULT NULL COMMENT '权限标识',
    icon        VARCHAR(64)  DEFAULT NULL COMMENT '图标',
    sort        INT          DEFAULT 0 COMMENT '排序',
    visible     TINYINT      NOT NULL DEFAULT 0 COMMENT '显示 0显示 1隐藏',
    status      TINYINT      NOT NULL DEFAULT 0 COMMENT '状态 0正常 1停用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='菜单权限';

-- 角色-菜单
CREATE TABLE sys_role_menu (
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, menu_id)
) ENGINE=InnoDB COMMENT='角色-菜单关联';

-- 字典类型
CREATE TABLE sys_dict_type (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    dict_name   VARCHAR(64)  NOT NULL COMMENT '字典名称',
    dict_type   VARCHAR(64)  NOT NULL COMMENT '字典类型',
    status      TINYINT      NOT NULL DEFAULT 0 COMMENT '状态 0正常 1停用',
    remark      VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_dict_type (dict_type)
) ENGINE=InnoDB COMMENT='字典类型';

-- 字典数据
CREATE TABLE sys_dict_data (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    dict_type   VARCHAR(64)  NOT NULL COMMENT '字典类型',
    dict_label  VARCHAR(64)  NOT NULL COMMENT '标签',
    dict_value  VARCHAR(64)  NOT NULL COMMENT '值',
    sort        INT          DEFAULT 0 COMMENT '排序',
    status      TINYINT      NOT NULL DEFAULT 0 COMMENT '状态 0正常 1停用',
    remark      VARCHAR(255) DEFAULT NULL,
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_dict_type (dict_type)
) ENGINE=InnoDB COMMENT='字典数据';

-- 操作日志
CREATE TABLE sys_oper_log (
    id             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    title          VARCHAR(64)   DEFAULT NULL COMMENT '模块标题',
    business_type  VARCHAR(32)   DEFAULT NULL COMMENT '业务类型',
    method         VARCHAR(255)  DEFAULT NULL COMMENT '方法名',
    request_method VARCHAR(16)   DEFAULT NULL COMMENT '请求方式',
    oper_name      VARCHAR(64)   DEFAULT NULL COMMENT '操作人',
    oper_url       VARCHAR(255)  DEFAULT NULL COMMENT '请求URL',
    oper_ip        VARCHAR(64)   DEFAULT NULL COMMENT '操作IP',
    oper_param     TEXT          COMMENT '请求参数',
    status         TINYINT       DEFAULT 0 COMMENT '状态 0成功 1失败',
    error_msg      TEXT          COMMENT '错误信息',
    oper_time      DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (id),
    KEY idx_oper_time (oper_time)
) ENGINE=InnoDB COMMENT='操作日志';

-- 系统参数
CREATE TABLE sys_config (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    config_name  VARCHAR(64)  NOT NULL COMMENT '参数名称',
    config_key   VARCHAR(64)  NOT NULL COMMENT '参数键',
    config_value VARCHAR(512) DEFAULT NULL COMMENT '参数值',
    remark       VARCHAR(255) DEFAULT NULL,
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_config_key (config_key)
) ENGINE=InnoDB COMMENT='系统参数';

-- ---------------------------------------------------------------------
-- 2. 停车场与车位资源 (LOT)
-- ---------------------------------------------------------------------

CREATE TABLE parking_lot (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    lot_code        VARCHAR(32)  DEFAULT NULL COMMENT '车场编码（移动端/设备对接用，如 gaoke）',
    lot_name        VARCHAR(128) NOT NULL COMMENT '停车场名称',
    address         VARCHAR(255) DEFAULT NULL COMMENT '地址',
    longitude       DECIMAL(10,6) DEFAULT NULL COMMENT '经度',
    latitude        DECIMAL(10,6) DEFAULT NULL COMMENT '纬度',
    business_hours  VARCHAR(64)  DEFAULT NULL COMMENT '营业时间',
    total_spaces    INT          NOT NULL DEFAULT 0 COMMENT '总车位数',
    contact_phone   VARCHAR(32)  DEFAULT NULL COMMENT '联系电话',
    image_url       VARCHAR(255) DEFAULT NULL COMMENT '图片',
    price_description VARCHAR(255) DEFAULT NULL COMMENT '面向 App 的价格说明',
    tags            VARCHAR(255) DEFAULT NULL COMMENT '面向 App 的标签，竖线分隔',
    entrance_name   VARCHAR(64)  DEFAULT NULL COMMENT '室外导航终点入口名称',
    geo_fence_meters INT         NOT NULL DEFAULT 50 COMMENT '到达电子围栏半径（米）',
    entry_floor_id  VARCHAR(32)  DEFAULT NULL COMMENT '入口楼层（对应 area_code）',
    nav_enabled     TINYINT      NOT NULL DEFAULT 0 COMMENT '是否已配置室内导航 0否 1是',
    rev             BIGINT       NOT NULL DEFAULT 0 COMMENT '配置版本号',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
    status          TINYINT      NOT NULL DEFAULT 0 COMMENT '状态 0运营中 1停用',
    remark          VARCHAR(255) DEFAULT NULL,
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_lot_code (lot_code)
) ENGINE=InnoDB COMMENT='停车场档案';

CREATE TABLE parking_area (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    lot_id      BIGINT       NOT NULL COMMENT '所属停车场',
    area_name   VARCHAR(64)  NOT NULL COMMENT '区域名称',
    area_code   VARCHAR(32)  DEFAULT NULL COMMENT '区域编码(A/B/C)',
    floor_no    VARCHAR(16)  DEFAULT NULL COMMENT '楼层',
    image_url   VARCHAR(255) DEFAULT NULL COMMENT '平面图/图片',
    map_url     VARCHAR(255) DEFAULT NULL COMMENT '地图底图',
    plan_width_px  INT          DEFAULT NULL COMMENT '平面图像素宽',
    plan_height_px INT          DEFAULT NULL COMMENT '平面图像素高',
    meters_per_px  DECIMAL(8,4) DEFAULT NULL COMMENT '比例尺：1 像素对应的米数',
    entry_node_code VARCHAR(32) DEFAULT NULL COMMENT '楼层入口节点编码',
    exit_node_code  VARCHAR(32) DEFAULT NULL COMMENT '楼层出口节点编码',
    nav_status     VARCHAR(16)  NOT NULL DEFAULT 'DRAFT' COMMENT '导航配置状态 DRAFT草稿/PUBLISHED已发布',
    rev            BIGINT       NOT NULL DEFAULT 0 COMMENT '配置版本号',
    deleted        TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
    sort        INT          DEFAULT 0 COMMENT '排序',
    remark      VARCHAR(255) DEFAULT NULL,
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_lot_id (lot_id)
) ENGINE=InnoDB COMMENT='楼层/区域';

CREATE TABLE parking_space (
    id              BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    lot_id          BIGINT      NOT NULL COMMENT '所属停车场',
    area_id         BIGINT      DEFAULT NULL COMMENT '所属区域',
    space_no        VARCHAR(32) NOT NULL COMMENT '车位编号',
    space_type      VARCHAR(32) NOT NULL DEFAULT 'STANDARD' COMMENT '类型 STANDARD标准/MECHANICAL立体/CHARGING充电/ACCESSIBLE无障碍/VIP',
    status          VARCHAR(32) NOT NULL DEFAULT 'FREE' COMMENT '状态 FREE空闲/OCCUPIED占用/FAULT故障/RESERVED预留',
    x_coordinate    DECIMAL(10,2) DEFAULT NULL COMMENT '平面图X坐标',
    y_coordinate    DECIMAL(10,2) DEFAULT NULL COMMENT '平面图Y坐标',
    width           DECIMAL(6,2) DEFAULT NULL COMMENT '车位图元宽度（米）',
    height          DECIMAL(6,2) DEFAULT NULL COMMENT '车位图元高度（米）',
    near_elevator   TINYINT     NOT NULL DEFAULT 0 COMMENT '是否近电梯 0否 1是',
    position_desc   VARCHAR(128) DEFAULT NULL COMMENT '位置描述文案',
    node_code       VARCHAR(32) DEFAULT NULL COMMENT '绑定的路网节点编码',
    sensor_id       BIGINT      DEFAULT NULL COMMENT '绑定地磁',
    camera_id       BIGINT      DEFAULT NULL COMMENT '绑定摄像机',
    occupied_plate  VARCHAR(16) DEFAULT NULL COMMENT '当前占用车牌',
    rev             BIGINT      NOT NULL DEFAULT 0 COMMENT '配置版本号',
    deleted         TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
    remark          VARCHAR(255) DEFAULT NULL,
    create_time     DATETIME    DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_space (lot_id, area_id, space_no),
    KEY idx_area_id (area_id)
) ENGINE=InnoDB COMMENT='车位档案';

-- ---------------------------------------------------------------------
-- 3. 设备管理 (DEV)
-- ---------------------------------------------------------------------

CREATE TABLE device (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    lot_id              BIGINT      NOT NULL COMMENT '所属停车场',
    device_type         VARCHAR(32) NOT NULL COMMENT '类型 GATE道闸/CAMERA摄像机/SENSOR地磁/GUIDE_SCREEN诱导屏/CHARGER充电桩',
    device_name         VARCHAR(64) NOT NULL COMMENT '设备名称',
    device_no           VARCHAR(64) NOT NULL COMMENT '设备编号',
    entrance_exit       VARCHAR(16) DEFAULT NULL COMMENT '道闸出入口 IN/OUT/INNER',
    ip                  VARCHAR(64) DEFAULT NULL COMMENT 'IP地址',
    protocol            VARCHAR(32) DEFAULT NULL COMMENT '协议',
    bind_space_id       BIGINT      DEFAULT NULL COMMENT '绑定车位(地磁)',
    status              VARCHAR(32) NOT NULL DEFAULT 'OFFLINE' COMMENT '状态 ONLINE在线/OFFLINE离线/FAULT故障',
    last_heartbeat_time DATETIME    DEFAULT NULL COMMENT '最后心跳时间',
    remark              VARCHAR(255) DEFAULT NULL,
    create_time         DATETIME    DEFAULT CURRENT_TIMESTAMP,
    update_time         DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_device_no (device_no),
    KEY idx_lot_id (lot_id)
) ENGINE=InnoDB COMMENT='设备';

CREATE TABLE device_alarm (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    device_id      BIGINT       NOT NULL COMMENT '设备',
    alarm_type     VARCHAR(32)  DEFAULT NULL COMMENT '告警类型 OFFLINE离线/FAULT故障/LOW_BATTERY低电量',
    alarm_content  VARCHAR(255) DEFAULT NULL COMMENT '告警内容',
    status         VARCHAR(32)  NOT NULL DEFAULT 'PENDING' COMMENT '状态 PENDING待处理/PROCESSED已处理',
    process_by     VARCHAR(64)  DEFAULT NULL COMMENT '处理人',
    process_time   DATETIME     DEFAULT NULL COMMENT '处理时间',
    process_result VARCHAR(255) DEFAULT NULL COMMENT '处理结果',
    create_time    DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_device_id (device_id)
) ENGINE=InnoDB COMMENT='设备告警/运维工单';

-- ---------------------------------------------------------------------
-- 4. 车辆与车牌 (VEH)
-- ---------------------------------------------------------------------

CREATE TABLE vehicle (
    id               BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    plate_no         VARCHAR(16) NOT NULL COMMENT '车牌号',
    vehicle_category VARCHAR(32) NOT NULL DEFAULT 'TEMP' COMMENT '车类 TEMP临停/MONTHLY月租/VISITOR访客',
    vehicle_brand    VARCHAR(32) DEFAULT NULL COMMENT '品牌',
    vehicle_color    VARCHAR(32) DEFAULT NULL COMMENT '颜色',
    owner_name       VARCHAR(64) DEFAULT NULL COMMENT '车主',
    owner_phone      VARCHAR(32) DEFAULT NULL COMMENT '联系方式',
    status           TINYINT     NOT NULL DEFAULT 0 COMMENT '状态 0正常 1停用',
    remark           VARCHAR(255) DEFAULT NULL,
    create_time      DATETIME    DEFAULT CURRENT_TIMESTAMP,
    update_time      DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_plate (plate_no)
) ENGINE=InnoDB COMMENT='车辆档案';

CREATE TABLE vehicle_list (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    plate_no    VARCHAR(16) NOT NULL COMMENT '车牌号',
    list_type   VARCHAR(16) NOT NULL COMMENT '类型 WHITE白名单/BLACK黑名单',
    reason      VARCHAR(255) DEFAULT NULL COMMENT '原因',
    status      TINYINT     NOT NULL DEFAULT 0 COMMENT '状态 0生效 1失效',
    start_time  DATETIME    DEFAULT NULL COMMENT '生效时间',
    end_time    DATETIME    DEFAULT NULL COMMENT '失效时间',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_plate_type (plate_no, list_type)
) ENGINE=InnoDB COMMENT='白/黑名单';

CREATE TABLE monthly_card (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    vehicle_id  BIGINT      DEFAULT NULL COMMENT '车辆',
    plate_no    VARCHAR(16) NOT NULL COMMENT '车牌号',
    card_type   VARCHAR(16) NOT NULL DEFAULT 'MONTH' COMMENT '类型 MONTH月卡/YEAR年卡',
    lot_ids     VARCHAR(255) DEFAULT NULL COMMENT '可用车场(逗号分隔)',
    start_time  DATETIME    DEFAULT NULL COMMENT '生效时间',
    end_time    DATETIME    DEFAULT NULL COMMENT '到期时间',
    price       DECIMAL(10,2) DEFAULT 0 COMMENT '价格',
    status      VARCHAR(16) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态 ACTIVE生效/EXPIRED过期/CANCELLED退订',
    auto_renew  TINYINT     NOT NULL DEFAULT 0 COMMENT '自动续费 0关闭 1开启',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_plate (plate_no),
    KEY idx_status_end (status, end_time)
) ENGINE=InnoDB COMMENT='月租车/年卡';

CREATE TABLE monthly_card_renew_record (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    card_id      BIGINT       NOT NULL COMMENT '月租卡',
    plate_no     VARCHAR(16)  NOT NULL COMMENT '车牌号',
    amount       DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '续费金额',
    period_start DATETIME     NOT NULL COMMENT '本次续费生效起点',
    period_end   DATETIME     NOT NULL COMMENT '续费后到期时间',
    source       VARCHAR(16)  NOT NULL DEFAULT 'AUTO' COMMENT '来源 AUTO自动/MANUAL人工',
    status       VARCHAR(16)  NOT NULL DEFAULT 'SUCCESS' COMMENT '状态 SUCCESS成功/FAILED失败',
    pay_channel  VARCHAR(16)  DEFAULT NULL COMMENT '扣费渠道',
    remark       VARCHAR(255) DEFAULT NULL COMMENT '备注/失败原因',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_card_period_status (card_id, period_start, status),
    KEY idx_plate (plate_no)
) ENGINE=InnoDB COMMENT='月租卡续费记录';

CREATE TABLE monthly_card_reminder (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    card_id     BIGINT      NOT NULL COMMENT '月租卡',
    plate_no    VARCHAR(16) NOT NULL COMMENT '车牌号',
    remind_type VARCHAR(16) NOT NULL COMMENT '类型 EXPIRING即将到期/EXPIRED已过期',
    days_left   INT         DEFAULT NULL COMMENT '剩余天数(已过期为负)',
    end_time    DATETIME    NOT NULL COMMENT '月卡到期时间',
    status      VARCHAR(16) NOT NULL DEFAULT 'UNREAD' COMMENT '状态 UNREAD未处理/HANDLED已处理',
    handle_by   VARCHAR(64) DEFAULT NULL COMMENT '处理人',
    handle_time DATETIME    DEFAULT NULL COMMENT '处理时间',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_card_type_end (card_id, remind_type, end_time),
    KEY idx_status (status)
) ENGINE=InnoDB COMMENT='月租卡到期提醒';

CREATE TABLE vehicle_access_record (
    id               BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    lot_id           BIGINT      NOT NULL COMMENT '停车场',
    plate_no         VARCHAR(16) NOT NULL COMMENT '车牌号',
    recognize_plate  VARCHAR(16) DEFAULT NULL COMMENT '识别车牌(可能需人工纠错)',
    entrance_exit    VARCHAR(8)  NOT NULL COMMENT '方向 IN进场/OUT出场',
    device_id        BIGINT      DEFAULT NULL COMMENT '通道设备',
    pass_time        DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '通行时间',
    image_url        VARCHAR(255) DEFAULT NULL COMMENT '抓拍图片',
    is_manual        TINYINT     NOT NULL DEFAULT 0 COMMENT '是否人工 0否 1是',
    create_time      DATETIME    DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_plate_time (plate_no, pass_time),
    KEY idx_lot_time (lot_id, pass_time)
) ENGINE=InnoDB COMMENT='车牌识别进出记录';

-- ---------------------------------------------------------------------
-- 5. 计费与订单 (FEE)
-- ---------------------------------------------------------------------

CREATE TABLE fee_rule (
    id                     BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    lot_id                 BIGINT       NOT NULL COMMENT '停车场',
    vehicle_category       VARCHAR(32)  NOT NULL DEFAULT 'TEMP' COMMENT '车类',
    rule_name              VARCHAR(64)  DEFAULT NULL COMMENT '规则名称',
    free_minutes           INT          NOT NULL DEFAULT 0 COMMENT '免费时长(分钟)',
    first_period_minutes   INT          NOT NULL DEFAULT 60 COMMENT '首时段(分钟)',
    first_period_price     DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '首时段价格(元)',
    unit_period_minutes    INT          NOT NULL DEFAULT 60 COMMENT '续时段(分钟)',
    unit_period_price      DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '续时段价格(元)',
    daily_cap              DECIMAL(10,2) DEFAULT NULL COMMENT '单日封顶(元)',
    night_start            VARCHAR(5)   DEFAULT NULL COMMENT '夜间起始(HH:mm)',
    night_end              VARCHAR(5)   DEFAULT NULL COMMENT '夜间结束(HH:mm)',
    night_unit_price       DECIMAL(10,2) DEFAULT NULL COMMENT '夜间单价(元/续时段)',
    status                 TINYINT      NOT NULL DEFAULT 0 COMMENT '状态 0启用 1停用',
    remark                 VARCHAR(255) DEFAULT NULL,
    create_time            DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time            DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_lot_cat (lot_id, vehicle_category)
) ENGINE=InnoDB COMMENT='计费规则';

CREATE TABLE fee_rule_template (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    template_name   VARCHAR(64)  NOT NULL COMMENT '模板名称',
    template_content TEXT         COMMENT '模板内容(JSON)',
    remark          VARCHAR(255) DEFAULT NULL,
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='收费标准模板';

CREATE TABLE parking_order (
    id                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no            VARCHAR(64)  NOT NULL COMMENT '订单号',
    lot_id              BIGINT       NOT NULL COMMENT '停车场',
    plate_no            VARCHAR(16)  NOT NULL COMMENT '车牌号',
    vehicle_id          BIGINT       DEFAULT NULL COMMENT '车辆',
    entrance_time       DATETIME     DEFAULT NULL COMMENT '入场时间',
    exit_time           DATETIME     DEFAULT NULL COMMENT '出场时间',
    parking_minutes     INT          DEFAULT 0 COMMENT '停车时长(分钟)',
    fee_amount          DECIMAL(10,2) DEFAULT 0 COMMENT '应付金额',
    discount_amount     DECIMAL(10,2) DEFAULT 0 COMMENT '优惠金额',
    pay_amount          DECIMAL(10,2) DEFAULT 0 COMMENT '实付金额',
    pay_status          VARCHAR(16)  NOT NULL DEFAULT 'UNPAID' COMMENT '支付状态 UNPAID/PAID/REFUNDED/CANCELLED',
    pay_channel         VARCHAR(32)  DEFAULT NULL COMMENT '渠道 WECHAT/ALIPAY/ETC/NO_SENSE/CASH',
    pay_time            DATETIME     DEFAULT NULL COMMENT '支付时间',
    exit_device_id      BIGINT       DEFAULT NULL COMMENT '出场设备',
    entrance_record_id  BIGINT       DEFAULT NULL COMMENT '入场记录',
    remark              VARCHAR(255) DEFAULT NULL,
    create_time         DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time         DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_plate_time (plate_no, entrance_time),
    KEY idx_pay_status (pay_status)
) ENGINE=InnoDB COMMENT='停车订单';

CREATE TABLE payment_record (
    id             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no       VARCHAR(64)   NOT NULL COMMENT '订单号',
    transaction_no VARCHAR(64)   DEFAULT NULL COMMENT '第三方流水号',
    channel        VARCHAR(32)   NOT NULL COMMENT '渠道',
    amount         DECIMAL(10,2) NOT NULL COMMENT '金额',
    status         VARCHAR(16)   NOT NULL DEFAULT 'SUCCESS' COMMENT '状态 SUCCESS/FAILED/REFUNDED',
    notify_time    DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '回调时间',
    raw_data       TEXT          COMMENT '回调原文',
    create_time    DATETIME      DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_transaction_no (transaction_no),
    KEY idx_order_no (order_no)
) ENGINE=InnoDB COMMENT='支付流水';

CREATE TABLE refund_record (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no    VARCHAR(64)  NOT NULL COMMENT '订单号',
    refund_no   VARCHAR(64)  NOT NULL COMMENT '退款单号',
    amount      DECIMAL(10,2) NOT NULL COMMENT '退款金额',
    reason      VARCHAR(255) DEFAULT NULL COMMENT '退款原因',
    status      VARCHAR(16)  NOT NULL DEFAULT 'PENDING' COMMENT '状态 PENDING待审批/APPROVED已通过/REJECTED已驳回/REFUNDED已退款',
    apply_by    VARCHAR(64)  DEFAULT NULL COMMENT '申请人',
    approve_by  VARCHAR(64)  DEFAULT NULL COMMENT '审批人',
    approve_time DATETIME    DEFAULT NULL COMMENT '审批时间',
    remark      VARCHAR(255) DEFAULT NULL,
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_refund_no (refund_no),
    KEY idx_order_no (order_no)
) ENGINE=InnoDB COMMENT='退款记录';

-- ---------------------------------------------------------------------
-- 6. 异常处理与运维 (EXC)
-- ---------------------------------------------------------------------

CREATE TABLE exception_record (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    lot_id         BIGINT       NOT NULL COMMENT '停车场',
    plate_no       VARCHAR(16)  DEFAULT NULL COMMENT '车牌号',
    exception_type VARCHAR(32)  NOT NULL COMMENT '类型 NO_ENTRY无入场记录/NO_PLATE无牌车/FOLLOW跟车/EQUIP_FAULT设备故障/OTHER',
    description    VARCHAR(255) DEFAULT NULL COMMENT '描述',
    handle_type    VARCHAR(32)  DEFAULT NULL COMMENT '处理方式 MANUAL_OPEN人工放行/SUPPLEMENT补录/RULE_FALLBACK规则兜底',
    handle_status  VARCHAR(16)  NOT NULL DEFAULT 'PENDING' COMMENT '状态 PENDING/处理中PROCESSING/已处理PROCESSED',
    handle_by      VARCHAR(64)  DEFAULT NULL COMMENT '处理人',
    handle_time    DATETIME     DEFAULT NULL COMMENT '处理时间',
    order_no       VARCHAR(64)  DEFAULT NULL COMMENT '关联订单',
    create_time    DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_lot_time (lot_id, create_time)
) ENGINE=InnoDB COMMENT='异常记录';

CREATE TABLE open_gate_record (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    device_id     BIGINT       NOT NULL COMMENT '道闸设备',
    lot_id        BIGINT       DEFAULT NULL COMMENT '停车场',
    plate_no      VARCHAR(16)  DEFAULT NULL COMMENT '车牌号',
    reason        VARCHAR(255) DEFAULT NULL COMMENT '放行原因',
    operator_id   BIGINT       DEFAULT NULL COMMENT '操作人ID',
    operator_name VARCHAR(64)  DEFAULT NULL COMMENT '操作人',
    image_url     VARCHAR(255) DEFAULT NULL COMMENT '抓拍凭证',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_device_time (device_id, create_time)
) ENGINE=InnoDB COMMENT='人工开闸/远程放行记录';

CREATE TABLE work_order (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no    VARCHAR(64)  NOT NULL COMMENT '工单号',
    type        VARCHAR(32)  NOT NULL DEFAULT 'APPEAL' COMMENT '类型 APPEAL申诉/DEVICE设备',
    title       VARCHAR(128) NOT NULL COMMENT '标题',
    content     VARCHAR(512) DEFAULT NULL COMMENT '内容',
    status      VARCHAR(16)  NOT NULL DEFAULT 'PENDING' COMMENT '状态 PENDING待处理/PROCESSING处理中/DONE已办结',
    applicant   VARCHAR(64)  DEFAULT NULL COMMENT '申请人',
    assignee    VARCHAR(64)  DEFAULT NULL COMMENT '处理人',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no)
) ENGINE=InnoDB COMMENT='申诉与工单';

-- ---------------------------------------------------------------------
-- 7. 移动端车主与车位预约 (APP)
--    供 Android 客户端（泊车通）调用 /api/app/** 使用
-- ---------------------------------------------------------------------

CREATE TABLE app_user (
    id           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    username     VARCHAR(32) DEFAULT NULL COMMENT '登录账号（账号密码注册）',
    password     VARCHAR(100) DEFAULT NULL COMMENT '密码（BCrypt 哈希）',
    phone        VARCHAR(16) DEFAULT NULL COMMENT '手机号（短信登录用户）',
    nickname     VARCHAR(64) DEFAULT NULL COMMENT '昵称',
    login_method VARCHAR(16) NOT NULL DEFAULT 'PHONE' COMMENT '最近登录方式 PHONE/WECHAT/ACCOUNT',
    status       TINYINT     NOT NULL DEFAULT 0 COMMENT '状态 0正常 1停用',
    last_login_time DATETIME DEFAULT NULL COMMENT '最近登录时间',
    create_time  DATETIME    DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_phone (phone),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB COMMENT='移动端车主账号';

CREATE TABLE app_user_vehicle (
    id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id    BIGINT      NOT NULL COMMENT '车主账号',
    plate_no   VARCHAR(16) NOT NULL COMMENT '绑定车牌',
    is_default TINYINT     NOT NULL DEFAULT 0 COMMENT '是否默认车牌 0否 1是',
    create_time DATETIME   DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME   DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_plate_no (plate_no),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB COMMENT='车主绑定车牌';

CREATE TABLE app_session (
    token       VARCHAR(64) NOT NULL COMMENT '登录令牌',
    user_id     BIGINT      NOT NULL COMMENT '车主',
    expires_at  DATETIME    NOT NULL COMMENT '过期时间',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (token),
    KEY idx_user (user_id)
) ENGINE=InnoDB COMMENT='移动端登录会话';

CREATE TABLE space_reservation (
    id              VARCHAR(36) NOT NULL COMMENT '预约编号',
    user_id         BIGINT      NOT NULL COMMENT '车主',
    lot_id          BIGINT      NOT NULL COMMENT '停车场',
    area_id         BIGINT      DEFAULT NULL COMMENT '区域/楼层',
    space_id        BIGINT      NOT NULL COMMENT '车位',
    lot_name        VARCHAR(128) DEFAULT NULL COMMENT '车场名称快照',
    floor_name      VARCHAR(64) DEFAULT NULL COMMENT '楼层名称快照',
    space_no        VARCHAR(32) DEFAULT NULL COMMENT '车位编号快照',
    status          VARCHAR(16) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态 ACTIVE预约中/CANCELLED已取消/EXPIRED已超时/ARRIVED已到达',
    created_at      DATETIME    NOT NULL COMMENT '创建时间',
    expires_at      DATETIME    NOT NULL COMMENT '保留截止时间',
    arrived_at      DATETIME    DEFAULT NULL COMMENT '到达时间',
    entry_record_id BIGINT      DEFAULT NULL COMMENT '确认入场生成的进出记录',
    entry_plate_no  VARCHAR(16) DEFAULT NULL COMMENT '确认入场车牌',
    entry_time      DATETIME    DEFAULT NULL COMMENT '确认入场时间',
    active_user_id  BIGINT GENERATED ALWAYS AS (IF(status = 'ACTIVE', user_id, NULL)) STORED COMMENT '仅 ACTIVE 参与唯一约束',
    active_space_id BIGINT GENERATED ALWAYS AS (IF(status = 'ACTIVE', space_id, NULL)) STORED COMMENT '仅 ACTIVE 参与唯一约束',
    PRIMARY KEY (id),
    UNIQUE KEY uk_active_user (active_user_id),
    UNIQUE KEY uk_active_space (active_space_id),
    KEY idx_user_time (user_id, created_at),
    KEY idx_space (space_id)
) ENGINE=InnoDB COMMENT='车位预约';

CREATE TABLE app_notice (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT      NOT NULL COMMENT '车主账号',
    notice_type VARCHAR(32) NOT NULL COMMENT '类型 PAY_SUCCESS/RESERVATION_EXPIRED/MONTHLY_EXPIRING/REFUND/INVOICE/SYSTEM',
    title       VARCHAR(128) NOT NULL COMMENT '标题',
    content     VARCHAR(512) DEFAULT NULL COMMENT '正文',
    related_no  VARCHAR(64) DEFAULT NULL COMMENT '关联单号',
    read_flag   TINYINT     NOT NULL DEFAULT 0 COMMENT '是否已读 0未读 1已读',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_read (user_id, read_flag),
    KEY idx_user_time (user_id, create_time)
) ENGINE=InnoDB COMMENT='App 站内消息';

CREATE TABLE invoice_request (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT       NOT NULL COMMENT '车主账号',
    order_no    VARCHAR(64)  NOT NULL COMMENT '订单号',
    plate_no    VARCHAR(16)  DEFAULT NULL COMMENT '车牌号',
    amount      DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '开票金额',
    title_type  VARCHAR(16)  NOT NULL DEFAULT 'PERSONAL' COMMENT '抬头类型 PERSONAL个人/COMPANY单位',
    title_name  VARCHAR(128) NOT NULL COMMENT '发票抬头',
    tax_no      VARCHAR(32)  DEFAULT NULL COMMENT '纳税人识别号',
    email       VARCHAR(128) DEFAULT NULL COMMENT '接收邮箱',
    status      VARCHAR(16)  NOT NULL DEFAULT 'PENDING' COMMENT '状态 PENDING待开票/ISSUED已开票/REJECTED已驳回',
    remark      VARCHAR(255) DEFAULT NULL COMMENT '备注/驳回原因',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user (user_id),
    KEY idx_status (status)
) ENGINE=InnoDB COMMENT='App 发票申请';

-- ---------------------------------------------------------------------
-- 8. 室内导航资产配置 (INDOOR)
--    管理端维护、App 只读；所有表带 rev 版本号与 deleted 软删墓碑
-- ---------------------------------------------------------------------

CREATE TABLE indoor_node (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    area_id     BIGINT       NOT NULL COMMENT '所属区域/楼层',
    node_code   VARCHAR(32)  NOT NULL COMMENT '楼层内唯一编码，如 N_A1_03',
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

CREATE TABLE indoor_edge (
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
) ENGINE=InnoDB COMMENT='室内有向路网边（单向即只存一个方向）';

CREATE TABLE beacon (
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

CREATE TABLE indoor_landmark (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    area_id    BIGINT      NOT NULL,
    type       VARCHAR(16) NOT NULL COMMENT 'ENTRANCE/EXIT/ELEVATOR/STAIRS/PILLAR/POI',
    x          DECIMAL(10,2) NOT NULL,
    y          DECIMAL(10,2) NOT NULL,
    width      DECIMAL(6,2) DEFAULT NULL COMMENT '柱子等面状要素',
    height     DECIMAL(6,2) DEFAULT NULL,
    label      VARCHAR(64) DEFAULT NULL,
    rev        BIGINT      NOT NULL DEFAULT 0,
    deleted    TINYINT     NOT NULL DEFAULT 0,
    create_time DATETIME   DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME   DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_area (area_id)
) ENGINE=InnoDB COMMENT='楼层设施标注（电梯/楼梯/出入口/柱子）';

CREATE TABLE sync_rev_counter (
    id          TINYINT NOT NULL DEFAULT 1,
    current_rev BIGINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='全局配置版本计数器';
INSERT INTO sync_rev_counter (id, current_rev) VALUES (1, 0);


-- =====================================================================
-- 初始数据（角色、菜单、字典、配置等）
-- =====================================================================
-- =====================================================================
-- 停车场导航停车后台管理系统 - 初始化种子数据
-- 默认管理员账号：admin / admin123
-- =====================================================================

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
