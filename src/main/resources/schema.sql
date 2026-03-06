-- 创建数据库
CREATE DATABASE IF NOT EXISTS hotel_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE hotel_management;

-- 房型表
CREATE TABLE IF NOT EXISTS room_type (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type_name VARCHAR(50) NOT NULL UNIQUE COMMENT '房型名称',
    description TEXT COMMENT '房型描述',
    base_price DECIMAL(10, 2) NOT NULL COMMENT '基础价格',
    weekend_price DECIMAL(10, 2) COMMENT '周末价格',
    holiday_price DECIMAL(10, 2) COMMENT '节假日价格',
    max_occupancy INT NOT NULL COMMENT '最大入住人数',
    area DOUBLE NOT NULL COMMENT '面积(平方米)',
    bed_type VARCHAR(50) COMMENT '床型',
    facilities TEXT COMMENT '设施',
    image_url VARCHAR(255) COMMENT '图片URL',
    active BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    create_time DATETIME NOT NULL COMMENT '创建时间',
    update_time DATETIME NOT NULL COMMENT '更新时间',
    INDEX idx_active (active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='房型表';

-- 房间表
CREATE TABLE IF NOT EXISTS room (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(20) NOT NULL UNIQUE COMMENT '房间号',
    room_type_id BIGINT NOT NULL COMMENT '房型ID',
    floor INT NOT NULL COMMENT '楼层',
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' COMMENT '房间状态',
    remarks TEXT COMMENT '备注',
    active BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    create_time DATETIME NOT NULL COMMENT '创建时间',
    update_time DATETIME NOT NULL COMMENT '更新时间',
    FOREIGN KEY (room_type_id) REFERENCES room_type(id),
    INDEX idx_status (status),
    INDEX idx_room_type (room_type_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='房间表';

-- 客户表
CREATE TABLE IF NOT EXISTS customer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) COMMENT '电话',
    id_card VARCHAR(18) COMMENT '身份证号',
    email VARCHAR(100) COMMENT '邮箱',
    gender VARCHAR(10) COMMENT '性别',
    address TEXT COMMENT '地址',
    remarks TEXT COMMENT '备注',
    create_time DATETIME NOT NULL COMMENT '创建时间',
    update_time DATETIME NOT NULL COMMENT '更新时间',
    INDEX idx_phone (phone),
    INDEX idx_id_card (id_card)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户表';

-- 订单表
CREATE TABLE IF NOT EXISTS booking (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    room_id BIGINT NOT NULL COMMENT '房间ID',
    check_in_date DATE NOT NULL COMMENT '入住日期',
    check_out_date DATE NOT NULL COMMENT '退房日期',
    nights INT NOT NULL COMMENT '入住天数',
    guests INT NOT NULL COMMENT '入住人数',
    total_price DECIMAL(10, 2) NOT NULL COMMENT '总价',
    deposit DECIMAL(10, 2) COMMENT '押金',
    paid_amount DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '已支付金额',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '订单状态',
    check_in_time DATETIME COMMENT '实际入住时间',
    check_out_time DATETIME COMMENT '实际退房时间',
    remarks TEXT COMMENT '备注',
    create_time DATETIME NOT NULL COMMENT '创建时间',
    update_time DATETIME NOT NULL COMMENT '更新时间',
    FOREIGN KEY (customer_id) REFERENCES customer(id),
    FOREIGN KEY (room_id) REFERENCES room(id),
    INDEX idx_status (status),
    INDEX idx_customer (customer_id),
    INDEX idx_room (room_id),
    INDEX idx_check_in_date (check_in_date),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

