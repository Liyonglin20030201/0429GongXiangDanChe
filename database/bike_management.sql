-- 高校共享单车管理系统数据库
-- 数据库版本：MySQL 8.0+
-- 创建时间：2026-04-29

-- 创建数据库
CREATE DATABASE IF NOT EXISTS bike_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE bike_management;

-- 1. 用户表（学生和教职工）
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名/学号/工号',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    user_type TINYINT NOT NULL DEFAULT 1 COMMENT '用户类型：1-学生，2-教职工',
    phone VARCHAR(20) NOT NULL COMMENT '手机号码',
    email VARCHAR(100) COMMENT '邮箱',
    department VARCHAR(100) COMMENT '学院/部门',
    balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '账户余额',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_username (username),
    INDEX idx_phone (phone),
    INDEX idx_user_type (user_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 管理员表
CREATE TABLE IF NOT EXISTS admins (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '管理员ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '管理员用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号码',
    role TINYINT DEFAULT 2 COMMENT '角色：1-超级管理员，2-普通管理员',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- 3. 站点表
CREATE TABLE IF NOT EXISTS stations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '站点ID',
    station_name VARCHAR(100) NOT NULL COMMENT '站点名称',
    station_code VARCHAR(20) NOT NULL UNIQUE COMMENT '站点编号',
    location_detail VARCHAR(255) NOT NULL COMMENT '详细位置描述',
    longitude DECIMAL(10,7) NOT NULL COMMENT '经度',
    latitude DECIMAL(10,7) NOT NULL COMMENT '纬度',
    total_capacity INT NOT NULL COMMENT '总容量（车位数）',
    available_spots INT COMMENT '可用车位数',
    available_bikes INT DEFAULT 0 COMMENT '可用车辆数',
    status TINYINT DEFAULT 1 COMMENT '状态：0-关闭，1-开放',
    remark VARCHAR(255) COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_station_code (station_code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站点表';

-- 4. 车辆表
CREATE TABLE IF NOT EXISTS bikes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '车辆ID',
    bike_code VARCHAR(20) NOT NULL UNIQUE COMMENT '车辆编号/二维码',
    bike_type VARCHAR(50) DEFAULT '普通单车' COMMENT '车辆类型',
    brand VARCHAR(50) COMMENT '品牌',
    model VARCHAR(50) COMMENT '型号',
    status TINYINT DEFAULT 0 COMMENT '车辆状态：0-可用，1-借出，2-维护中，3-故障',
    current_station_id BIGINT COMMENT '当前站点ID',
    last_check_time DATETIME COMMENT '上次检查时间',
    next_maintenance_date DATE COMMENT '下次保养日期',
    total_rides INT DEFAULT 0 COMMENT '总骑行次数',
    total_distance DECIMAL(10,2) DEFAULT 0.00 COMMENT '总骑行距离(公里)',
    purchase_date DATE COMMENT '购买日期',
    remark VARCHAR(255) COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_bike_code (bike_code),
    INDEX idx_status (status),
    INDEX idx_current_station (current_station_id),
    FOREIGN KEY (current_station_id) REFERENCES stations(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆表';

-- 5. 订单表
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(32) NOT NULL UNIQUE COMMENT '订单编号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    bike_id BIGINT NOT NULL COMMENT '车辆ID',
    start_station_id BIGINT NOT NULL COMMENT '借车站点ID',
    end_station_id BIGINT COMMENT '还车站点ID',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    duration_minutes INT COMMENT '骑行时长（分钟）',
    distance_km DECIMAL(10,2) COMMENT '骑行距离（公里）',
    total_amount DECIMAL(10,2) COMMENT '订单总金额',
    discount_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
    actual_amount DECIMAL(10,2) COMMENT '实际支付金额',
    pay_status TINYINT DEFAULT 0 COMMENT '支付状态：0-未支付，1-已支付，2-退款',
    pay_time DATETIME COMMENT '支付时间',
    status TINYINT DEFAULT 0 COMMENT '订单状态：0-进行中，1-已完成，2-已取消，3-异常',
    remark VARCHAR(255) COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_order_no (order_no),
    INDEX idx_user_id (user_id),
    INDEX idx_bike_id (bike_id),
    INDEX idx_status (status),
    INDEX idx_pay_status (pay_status),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (bike_id) REFERENCES bikes(id),
    FOREIGN KEY (start_station_id) REFERENCES stations(id),
    FOREIGN KEY (end_station_id) REFERENCES stations(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 6. 异常记录表
CREATE TABLE IF NOT EXISTS abnormal_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    order_id BIGINT COMMENT '关联订单ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    bike_id BIGINT NOT NULL COMMENT '车辆ID',
    station_id BIGINT COMMENT '站点ID',
    abnormal_type TINYINT NOT NULL COMMENT '异常类型：1-车辆故障，2-还车异常，3-其他异常',
    description VARCHAR(500) NOT NULL COMMENT '异常描述',
    image_urls VARCHAR(500) COMMENT '图片URL（多个用逗号分隔）',
    status TINYINT DEFAULT 0 COMMENT '处理状态：0-待处理，1-处理中，2-已解决，3-已驳回',
    handler_id BIGINT COMMENT '处理人ID',
    handle_result VARCHAR(500) COMMENT '处理结果',
    handle_time DATETIME COMMENT '处理时间',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_status (status),
    INDEX idx_user_id (user_id),
    INDEX idx_bike_id (bike_id),
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (bike_id) REFERENCES bikes(id),
    FOREIGN KEY (station_id) REFERENCES stations(id),
    FOREIGN KEY (handler_id) REFERENCES admins(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='异常记录表';

-- 7. 计费规则表
CREATE TABLE IF NOT EXISTS pricing_rules (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '规则ID',
    rule_name VARCHAR(100) NOT NULL COMMENT '规则名称',
    user_type TINYINT NOT NULL COMMENT '用户类型：1-学生，2-教职工',
    base_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '起步价',
    base_duration INT DEFAULT 30 COMMENT '起步时长（分钟）',
    unit_price DECIMAL(10,2) DEFAULT 0.50 COMMENT '超出后单价（元/30分钟）',
    max_daily_price DECIMAL(10,2) DEFAULT 10.00 COMMENT '每日最高价格',
    free_duration INT DEFAULT 0 COMMENT '免费时长（分钟）',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    effective_date DATE COMMENT '生效日期',
    expire_date DATE COMMENT '失效日期',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_user_type (user_type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计费规则表';

-- 8. 车辆维护记录表
CREATE TABLE IF NOT EXISTS maintenance_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    bike_id BIGINT NOT NULL COMMENT '车辆ID',
    maintenance_type TINYINT NOT NULL COMMENT '维护类型：1-日常检查，2-故障维修，3-定期保养',
    description VARCHAR(500) NOT NULL COMMENT '维护内容描述',
    cost DECIMAL(10,2) DEFAULT 0.00 COMMENT '维护费用',
    handler_id BIGINT NOT NULL COMMENT '处理人ID',
    maintenance_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '维护时间',
    remark VARCHAR(255) COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_bike_id (bike_id),
    INDEX idx_maintenance_time (maintenance_time),
    FOREIGN KEY (bike_id) REFERENCES bikes(id),
    FOREIGN KEY (handler_id) REFERENCES admins(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆维护记录表';

-- 9. 消息通知表
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    user_name VARCHAR(50) NOT NULL COMMENT '用户名称',
    notification_type TINYINT NOT NULL COMMENT '通知类型：1-借车成功，2-还车成功，3-余额不足，4-异常处理，5-站点饱和',
    title VARCHAR(100) NOT NULL COMMENT '通知标题',
    content TEXT NOT NULL COMMENT '通知内容',
    related_id BIGINT DEFAULT NULL COMMENT '关联ID（订单ID、异常记录ID等）',
    is_read TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
    read_time DATETIME DEFAULT NULL COMMENT '阅读时间',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    INDEX idx_user_id (user_id),
    INDEX idx_notification_type (notification_type),
    INDEX idx_is_read (is_read),
    FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息通知表';

-- 10. 积分表
CREATE TABLE IF NOT EXISTS user_points (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    user_name VARCHAR(50) NOT NULL COMMENT '用户名称',
    total_points INT NOT NULL DEFAULT 0 COMMENT '总积分',
    available_points INT NOT NULL DEFAULT 0 COMMENT '可用积分',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    UNIQUE KEY uk_user_id (user_id),
    FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户积分表';

-- 11. 积分流水表
CREATE TABLE IF NOT EXISTS point_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    user_name VARCHAR(50) NOT NULL COMMENT '用户名称',
    change_type TINYINT NOT NULL COMMENT '变更类型：1-骑行获得，2-兑换消耗，3-活动奖励',
    points INT NOT NULL COMMENT '积分变更数量',
    balance INT NOT NULL COMMENT '变更后余额',
    related_id BIGINT DEFAULT NULL COMMENT '关联ID（订单ID、优惠券ID等）',
    description VARCHAR(200) DEFAULT NULL COMMENT '描述',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    INDEX idx_user_id (user_id),
    INDEX idx_change_type (change_type),
    FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='积分流水表';

-- 12. 优惠券表
CREATE TABLE IF NOT EXISTS coupons (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    coupon_code VARCHAR(50) NOT NULL COMMENT '优惠券编码',
    coupon_name VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    coupon_type TINYINT NOT NULL COMMENT '优惠券类型：1-固定金额，2-折扣',
    value DECIMAL(10,2) NOT NULL COMMENT '优惠券价值',
    min_amount DECIMAL(10,2) DEFAULT NULL COMMENT '最低消费金额',
    valid_from DATETIME NOT NULL COMMENT '有效期开始',
    valid_to DATETIME NOT NULL COMMENT '有效期结束',
    stock INT NOT NULL DEFAULT 1000 COMMENT '库存',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    UNIQUE KEY uk_coupon_code (coupon_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券表';

-- 13. 用户优惠券表
CREATE TABLE IF NOT EXISTS user_coupons (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    user_name VARCHAR(50) NOT NULL COMMENT '用户名称',
    coupon_id BIGINT NOT NULL COMMENT '优惠券ID',
    coupon_code VARCHAR(50) NOT NULL COMMENT '优惠券编码',
    coupon_name VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    coupon_type TINYINT NOT NULL COMMENT '优惠券类型',
    value DECIMAL(10,2) NOT NULL COMMENT '优惠券价值',
    min_amount DECIMAL(10,2) DEFAULT NULL COMMENT '最低消费金额',
    valid_from DATETIME NOT NULL COMMENT '有效期开始',
    valid_to DATETIME NOT NULL COMMENT '有效期结束',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-未使用，2-已使用，3-已过期',
    used_order_no VARCHAR(50) DEFAULT NULL COMMENT '使用的订单编号',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    INDEX idx_user_id (user_id),
    INDEX idx_coupon_id (coupon_id),
    INDEX idx_status (status),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (coupon_id) REFERENCES coupons(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户优惠券表';

-- 14. 运维调度表
CREATE TABLE IF NOT EXISTS dispatch_tasks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    task_code VARCHAR(50) NOT NULL COMMENT '任务编号',
    task_type TINYINT NOT NULL COMMENT '任务类型：1-车辆调度，2-站点维护',
    source_station_id BIGINT DEFAULT NULL COMMENT '源站点ID',
    source_station_name VARCHAR(100) DEFAULT NULL COMMENT '源站点名称',
    target_station_id BIGINT DEFAULT NULL COMMENT '目标站点ID',
    target_station_name VARCHAR(100) DEFAULT NULL COMMENT '目标站点名称',
    bike_count INT NOT NULL DEFAULT 0 COMMENT '车辆数量',
    priority TINYINT NOT NULL DEFAULT 2 COMMENT '优先级：1-紧急，2-普通，3-低',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待处理，1-处理中，2-已完成，3-已取消',
    assigned_person VARCHAR(50) DEFAULT NULL COMMENT '指派人员',
    start_time DATETIME DEFAULT NULL COMMENT '开始时间',
    end_time DATETIME DEFAULT NULL COMMENT '结束时间',
    description VARCHAR(500) DEFAULT NULL COMMENT '任务描述',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    UNIQUE KEY uk_task_code (task_code),
    INDEX idx_status (status),
    INDEX idx_priority (priority),
    FOREIGN KEY (source_station_id) REFERENCES stations(id),
    FOREIGN KEY (target_station_id) REFERENCES stations(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='运维调度表';

-- 15. 调度执行记录表
CREATE TABLE IF NOT EXISTS dispatch_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    task_code VARCHAR(50) NOT NULL COMMENT '任务编号',
    operator VARCHAR(50) NOT NULL COMMENT '操作人',
    action VARCHAR(50) NOT NULL COMMENT '操作类型：开始执行，完成任务，取消任务',
    bike_count INT DEFAULT NULL COMMENT '实际搬运数量',
    before_source_bikes INT DEFAULT NULL COMMENT '源站点搬运前车辆数',
    after_source_bikes INT DEFAULT NULL COMMENT '源站点搬运后车辆数',
    before_target_bikes INT DEFAULT NULL COMMENT '目标站点搬运前车辆数',
    after_target_bikes INT DEFAULT NULL COMMENT '目标站点搬运后车辆数',
    remarks VARCHAR(500) DEFAULT NULL COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    INDEX idx_task_id (task_id),
    INDEX idx_operator (operator),
    FOREIGN KEY (task_id) REFERENCES dispatch_tasks(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='调度执行记录表';

-- 16. 积分规则配置表
CREATE TABLE IF NOT EXISTS point_rules (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    rule_name VARCHAR(100) NOT NULL COMMENT '规则名称',
    ride_points INT NOT NULL DEFAULT 5 COMMENT '每笔骑行获得积分',
    coupon_exchange_points INT NOT NULL DEFAULT 100 COMMENT '兑换优惠券所需积分',
    points_to_amount DECIMAL(10,2) NOT NULL DEFAULT 0.1 COMMENT '积分抵扣比例（1积分=多少元）',
    max_deduction_percent INT NOT NULL DEFAULT 30 COMMENT '单次最大抵扣百分比',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='积分规则配置表';

-- ==================== 初始化数据 ====================

-- 初始化管理员账号（密码：admin123，使用BCrypt加密）
INSERT INTO admins (username, password, real_name, phone, role, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '超级管理员', '13800138000', 1, 1),
('manager', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '普通管理员', '13800138001', 2, 1);

-- 初始化计费规则
INSERT INTO pricing_rules (rule_name, user_type, base_price, base_duration, unit_price, max_daily_price, free_duration, status) VALUES
('学生计费规则', 1, 0.50, 30, 0.50, 10.00, 0, 1),
('教职工计费规则', 2, 1.00, 30, 0.50, 15.00, 0, 1);

-- 初始化测试用户（密码：123456）
INSERT INTO users (username, password, real_name, user_type, phone, email, department, balance, status) VALUES
('2024001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '张三', 1, '13900139001', 'zhangsan@example.edu', '计算机学院', 50.00, 1),
('2024002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '李四', 1, '13900139002', 'lisi@example.edu', '经济管理学院', 30.00, 1),
('T001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '王老师', 2, '13900139003', 'wanglaoshi@example.edu', '机械工程学院', 100.00, 1);

-- 初始化测试站点
INSERT INTO stations (station_name, station_code, location_detail, longitude, latitude, total_capacity, available_spots, available_bikes, status, remark) VALUES
('图书馆站点', 'ST001', '图书馆正门东侧', 116.397428, 39.90923, 50, 30, 20, 1, '靠近主要教学楼，人流量大'),
('食堂站点', 'ST002', '第一食堂北侧', 116.398428, 39.91023, 30, 15, 15, 1, '用餐高峰期人流量大'),
('宿舍区站点', 'ST003', '学生宿舍1号楼南侧', 116.396428, 39.90823, 40, 20, 20, 1, '学生出行主要起点'),
('教学楼站点', 'ST004', '第一教学楼西侧', 116.397428, 39.91123, 45, 25, 20, 1, '上下课高峰期使用频繁'),
('体育馆站点', 'ST005', '体育馆正门', 116.399428, 39.90723, 25, 10, 15, 1, '运动锻炼期间使用较多');

-- 初始化测试车辆
INSERT INTO bikes (bike_code, bike_type, brand, model, status, current_station_id, total_rides, total_distance, purchase_date) VALUES
('B001', '普通单车', '永久', '经典款', 0, 1, 45, 120.50, '2025-01-15'),
('B002', '普通单车', '永久', '经典款', 0, 1, 32, 89.20, '2025-01-15'),
('B003', '普通单车', '凤凰', '标准款', 0, 1, 28, 75.80, '2025-01-20'),
('B004', '普通单车', '永久', '经典款', 0, 2, 56, 156.30, '2025-01-15'),
('B005', '普通单车', '凤凰', '标准款', 0, 2, 41, 110.60, '2025-01-20'),
('B006', '普通单车', '永久', '经典款', 0, 3, 33, 88.40, '2025-01-15'),
('B007', '普通单车', '凤凰', '标准款', 0, 3, 27, 72.30, '2025-01-20'),
('B008', '普通单车', '永久', '经典款', 0, 4, 62, 168.90, '2025-01-15'),
('B009', '普通单车', '凤凰', '标准款', 0, 4, 44, 123.50, '2025-01-20'),
('B010', '普通单车', '永久', '经典款', 0, 5, 19, 52.60, '2025-01-15');

-- 初始化积分规则
INSERT INTO point_rules (rule_name, ride_points, coupon_exchange_points, points_to_amount, max_deduction_percent, status) VALUES
('默认积分规则', 5, 100, 0.1, 30, 1);
