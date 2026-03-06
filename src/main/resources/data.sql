-- 插入示例房型数据
INSERT INTO room_type (type_name, description, base_price, weekend_price, holiday_price, max_occupancy, area, bed_type, facilities, image_url, active, create_time, update_time) VALUES
('标准单人间', '舒适的单人房间，适合商务出行', 188.00, 228.00, 268.00, 1, 18.5, '单人床', '["免费WiFi", "24小时热水", "空调", "电视", "独立卫浴"]', 'https://via.placeholder.com/300x200?text=Single+Room', TRUE, NOW(), NOW()),
('标准双人间', '温馨的双人房间，配备两张单人床', 288.00, 328.00, 388.00, 2, 25.0, '两张单人床', '["免费WiFi", "24小时热水", "空调", "电视", "独立卫浴", "迷你吧"]', 'https://via.placeholder.com/300x200?text=Double+Room', TRUE, NOW(), NOW()),
('豪华大床房', '豪华舒适的大床房，适合情侣入住', 388.00, 448.00, 528.00, 2, 30.0, '大床', '["免费WiFi", "24小时热水", "空调", "电视", "独立卫浴", "迷你吧", "浴缸"]', 'https://via.placeholder.com/300x200?text=Deluxe+Room', TRUE, NOW(), NOW()),
('商务套房', '宽敞的商务套房，配有独立办公区', 588.00, 668.00, 788.00, 3, 45.0, '大床+沙发床', '["免费WiFi", "24小时热水", "空调", "电视", "独立卫浴", "迷你吧", "浴缸", "办公桌", "会客区"]', 'https://via.placeholder.com/300x200?text=Suite', TRUE, NOW(), NOW());

-- 插入示例房间数据
INSERT INTO room (room_number, room_type_id, floor, status, remarks, active, create_time, update_time) VALUES
('101', 1, 1, 'AVAILABLE', NULL, TRUE, NOW(), NOW()),
('102', 1, 1, 'AVAILABLE', NULL, TRUE, NOW(), NOW()),
('103', 2, 1, 'AVAILABLE', NULL, TRUE, NOW(), NOW()),
('104', 2, 1, 'AVAILABLE', NULL, TRUE, NOW(), NOW()),
('201', 3, 2, 'AVAILABLE', NULL, TRUE, NOW(), NOW()),
('202', 3, 2, 'AVAILABLE', NULL, TRUE, NOW(), NOW()),
('203', 3, 2, 'AVAILABLE', NULL, TRUE, NOW(), NOW()),
('301', 4, 3, 'AVAILABLE', NULL, TRUE, NOW(), NOW()),
('302', 4, 3, 'AVAILABLE', NULL, TRUE, NOW(), NOW());

-- 插入示例客户数据
INSERT INTO customer (name, phone, id_card, email, gender, address, remarks, create_time, update_time) VALUES
('张三', '13800138001', '110101199001011234', 'zhangsan@example.com', '男', '北京市朝阳区', NULL, NOW(), NOW()),
('李四', '13800138002', '110101199002022345', 'lisi@example.com', '女', '上海市浦东新区', NULL, NOW(), NOW()),
('王五', '13800138003', '110101199003033456', 'wangwu@example.com', '男', '广州市天河区', NULL, NOW(), NOW());

