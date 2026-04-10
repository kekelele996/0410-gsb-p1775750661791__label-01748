-- 仓库管理系统数据库初始化脚本
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

CREATE DATABASE IF NOT EXISTS warehouse DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE warehouse;

-- 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(BCrypt加密)',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    status TINYINT DEFAULT 1 COMMENT '状态:0禁用,1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- 商品表
DROP TABLE IF EXISTS product;
CREATE TABLE product (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '商品编码',
    name VARCHAR(100) NOT NULL COMMENT '商品名称',
    category VARCHAR(50) COMMENT '分类',
    unit VARCHAR(20) COMMENT '单位',
    spec VARCHAR(100) COMMENT '规格',
    price DECIMAL(10,2) DEFAULT 0 COMMENT '参考价格',
    status TINYINT DEFAULT 1 COMMENT '状态:0停用,1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- 库存表
DROP TABLE IF EXISTS inventory;
CREATE TABLE inventory (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id BIGINT NOT NULL COMMENT '商品ID',
    quantity INT DEFAULT 0 COMMENT '库存数量',
    location VARCHAR(50) COMMENT '库位',
    warning_quantity INT DEFAULT 10 COMMENT '预警数量',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库存表';

-- 入库记录表
DROP TABLE IF EXISTS stock_in;
CREATE TABLE stock_in (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '入库单号',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    quantity INT NOT NULL COMMENT '入库数量',
    price DECIMAL(10,2) COMMENT '入库单价',
    supplier VARCHAR(100) COMMENT '供应商',
    remark VARCHAR(255) COMMENT '备注',
    operator_id BIGINT COMMENT '操作人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='入库记录表';

-- 出库记录表
DROP TABLE IF EXISTS stock_out;
CREATE TABLE stock_out (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '出库单号',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    quantity INT NOT NULL COMMENT '出库数量',
    receiver VARCHAR(100) COMMENT '领用人/客户',
    remark VARCHAR(255) COMMENT '备注',
    operator_id BIGINT COMMENT '操作人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='出库记录表';

-- 操作日志表
DROP TABLE IF EXISTS operation_log;
CREATE TABLE operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT COMMENT '用户ID',
    username VARCHAR(50) COMMENT '用户名',
    module VARCHAR(50) COMMENT '模块',
    action VARCHAR(50) COMMENT '操作类型',
    content TEXT COMMENT '操作内容',
    ip VARCHAR(50) COMMENT 'IP地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- ===================== 初始化数据 =====================

-- 初始化用户 (密码使用BCrypt加密，原始密码: admin123)
-- BCrypt hash for 'admin123': $2a$10$YxBE3FjJLRgy.gmZy71QD.qsssmsJybahvvYOmnrDVFj6WGJ3HkMa
INSERT INTO sys_user (username, password, real_name, phone, status) VALUES 
('admin', '$2a$10$YxBE3FjJLRgy.gmZy71QD.qsssmsJybahvvYOmnrDVFj6WGJ3HkMa', '系统管理员', '13800000001', 1),
('zhangsan', '$2a$10$YxBE3FjJLRgy.gmZy71QD.qsssmsJybahvvYOmnrDVFj6WGJ3HkMa', '张三', '13800000002', 1),
('lisi', '$2a$10$YxBE3FjJLRgy.gmZy71QD.qsssmsJybahvvYOmnrDVFj6WGJ3HkMa', '李四', '13800000003', 1),
('wangwu', '$2a$10$YxBE3FjJLRgy.gmZy71QD.qsssmsJybahvvYOmnrDVFj6WGJ3HkMa', '王五', '13800000004', 1);

-- 初始化商品
INSERT INTO product (code, name, category, unit, spec, price, status) VALUES 
('P001', '联想笔记本电脑', '电子产品', '台', 'ThinkPad E14', 5299.00, 1),
('P002', '戴尔显示器', '电子产品', '台', '24英寸 IPS', 1299.00, 1),
('P003', '罗技无线鼠标', '电子产品', '个', 'M330', 129.00, 1),
('P004', '机械键盘', '电子产品', '个', '87键青轴', 299.00, 1),
('P005', 'A4打印纸', '办公用品', '箱', '70g 500张/包', 89.00, 1),
('P006', '中性笔', '办公用品', '盒', '0.5mm黑色 12支装', 15.00, 1),
('P007', '文件夹', '办公用品', '个', 'A4双夹', 8.50, 1),
('P008', '订书机', '办公用品', '个', '标准型', 25.00, 1),
('P009', '办公椅', '办公家具', '把', '人体工学椅', 899.00, 1),
('P010', '办公桌', '办公家具', '张', '1.4m 钢木结构', 680.00, 1);

-- 初始化库存
INSERT INTO inventory (product_id, quantity, location, warning_quantity) VALUES 
(1, 50, 'A-01-01', 10),
(2, 80, 'A-01-02', 15),
(3, 200, 'A-02-01', 30),
(4, 150, 'A-02-02', 20),
(5, 100, 'B-01-01', 20),
(6, 500, 'B-01-02', 50),
(7, 300, 'B-02-01', 50),
(8, 100, 'B-02-02', 20),
(9, 30, 'C-01-01', 5),
(10, 20, 'C-01-02', 5);

-- 初始化入库记录
INSERT INTO stock_in (order_no, product_id, quantity, price, supplier, remark, operator_id, create_time) VALUES 
('IN202602060001', 1, 30, 4800.00, '联想科技有限公司', '首批采购', 1, '2026-02-01 09:00:00'),
('IN202602060002', 2, 50, 1100.00, '戴尔中国', '显示器采购', 1, '2026-02-01 10:30:00'),
('IN202602060003', 3, 100, 99.00, '罗技中国', '鼠标补货', 2, '2026-02-02 14:00:00'),
('IN202602060004', 5, 50, 75.00, '晨光文具', '办公用品采购', 2, '2026-02-03 09:30:00'),
('IN202602060005', 6, 200, 12.00, '晨光文具', '中性笔补货', 3, '2026-02-04 11:00:00'),
('IN202602060006', 9, 20, 750.00, '震旦家具', '办公椅采购', 1, '2026-02-05 15:00:00');

-- 初始化出库记录
INSERT INTO stock_out (order_no, product_id, quantity, receiver, remark, operator_id, create_time) VALUES 
('OUT202602060001', 1, 5, '研发部', '新员工配置', 1, '2026-02-02 10:00:00'),
('OUT202602060002', 2, 10, '市场部', '办公设备更新', 1, '2026-02-02 14:30:00'),
('OUT202602060003', 3, 20, '全公司', '鼠标更换', 2, '2026-02-03 09:00:00'),
('OUT202602060004', 5, 10, '行政部', '日常领用', 3, '2026-02-04 16:00:00'),
('OUT202602060005', 6, 50, '全公司', '办公用品发放', 2, '2026-02-05 10:30:00');

-- 初始化操作日志
INSERT INTO operation_log (user_id, username, module, action, content, ip, create_time) VALUES 
(1, 'admin', '商品管理', '新增', '新增商品: 联想笔记本电脑 (P001)', '192.168.1.100', '2026-02-01 08:30:00'),
(1, 'admin', '入库管理', '入库', '入库商品: 联想笔记本电脑, 数量: 30', '192.168.1.100', '2026-02-01 09:00:00'),
(2, 'zhangsan', '入库管理', '入库', '入库商品: 罗技无线鼠标, 数量: 100', '192.168.1.101', '2026-02-02 14:00:00'),
(1, 'admin', '出库管理', '出库', '出库商品: 联想笔记本电脑, 数量: 5, 领用人: 研发部', '192.168.1.100', '2026-02-02 10:00:00'),
(3, 'lisi', '库存管理', '查询', '查询库存列表', '192.168.1.102', '2026-02-03 11:00:00');
