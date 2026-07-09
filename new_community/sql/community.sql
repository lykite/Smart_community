CREATE DATABASE IF NOT EXISTS community DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE new_community;

DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(64) NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    nickname VARCHAR(64) COMMENT '昵称',
    name VARCHAR(64) COMMENT '真实姓名',
    email VARCHAR(128) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    status TINYINT DEFAULT 1 COMMENT '状态 1启用 0禁用',
    avatar VARCHAR(255) COMMENT '头像',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(64) NOT NULL COMMENT '角色名称',
    code VARCHAR(64) NOT NULL COMMENT '角色编码',
    description VARCHAR(255) COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态 1启用 0禁用',
    user_count INT DEFAULT 0 COMMENT '用户数量',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(64) NOT NULL COMMENT '菜单名称',
    path VARCHAR(255) COMMENT '路由路径',
    component VARCHAR(255) COMMENT '组件路径',
    redirect VARCHAR(255) COMMENT '重定向',
    permission VARCHAR(128) COMMENT '权限标识',
    type TINYINT COMMENT '类型 1目录 2菜单 3按钮',
    icon VARCHAR(64) COMMENT '图标',
    sort INT DEFAULT 0 COMMENT '排序',
    parent_id BIGINT DEFAULT 0 COMMENT '父级ID',
    visible TINYINT DEFAULT 1 COMMENT '是否显示 1显示 0隐藏',
    status TINYINT DEFAULT 1 COMMENT '状态 1启用 0禁用',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    UNIQUE KEY uk_role_menu (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

DROP TABLE IF EXISTS sys_operation_log;
CREATE TABLE sys_operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(64) COMMENT '操作用户',
    operation VARCHAR(128) COMMENT '操作描述',
    method VARCHAR(255) COMMENT '请求方法',
    params TEXT COMMENT '请求参数',
    ip VARCHAR(64) COMMENT 'IP地址',
    location VARCHAR(255) COMMENT '位置',
    time DATETIME COMMENT '操作时间',
    status TINYINT COMMENT '状态 1成功 0失败',
    elapsed_ms BIGINT COMMENT '耗时毫秒',
    cost_ms BIGINT COMMENT '成本毫秒'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

DROP TABLE IF EXISTS community;
CREATE TABLE community (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(128) NOT NULL COMMENT '小区名称',
    address VARCHAR(255) COMMENT '地址',
    area DECIMAL(12,2) COMMENT '占地面积(平方米)',
    building_count INT DEFAULT 0 COMMENT '楼栋数',
    house_count INT DEFAULT 0 COMMENT '房屋数',
    resident_count INT DEFAULT 0 COMMENT '住户数',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    description TEXT COMMENT '描述',
    longitude DECIMAL(12,7) COMMENT '经度（百度坐标系 BD09）',
    latitude DECIMAL(12,7) COMMENT '纬度（百度坐标系 BD09）',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小区信息表';

DROP TABLE IF EXISTS person;
CREATE TABLE person (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(64) NOT NULL COMMENT '姓名',
    gender VARCHAR(10) COMMENT '性别',
    age INT COMMENT '年龄',
    phone VARCHAR(20) COMMENT '手机号',
    id_card VARCHAR(20) COMMENT '身份证号',
    building VARCHAR(20) COMMENT '楼栋',
    unit VARCHAR(20) COMMENT '单元',
    room VARCHAR(20) COMMENT '房号',
    household_size INT COMMENT '家庭人口',
    move_in_date DATE COMMENT '入住日期',
    avatar VARCHAR(255) COMMENT '头像',
    face_id VARCHAR(64) COMMENT '人脸ID',
    status TINYINT DEFAULT 1 COMMENT '状态 1正常 0停用',
    longitude DECIMAL(12,7) COMMENT '经度（百度坐标系 BD09），为空时使用小区中心+楼栋偏移',
    latitude DECIMAL(12,7) COMMENT '纬度（百度坐标系 BD09），为空时使用小区中心+楼栋偏移',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_building (building)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='住户信息表';

DROP TABLE IF EXISTS house;
CREATE TABLE house (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    building VARCHAR(20) NOT NULL COMMENT '楼栋',
    unit VARCHAR(20) NOT NULL COMMENT '单元',
    room VARCHAR(20) NOT NULL COMMENT '房号',
    area DECIMAL(10,2) COMMENT '面积(平方米)',
    type VARCHAR(50) COMMENT '户型',
    floor INT COMMENT '所在楼层',
    total_floor INT COMMENT '总楼层',
    owner_id BIGINT COMMENT '业主ID',
    owner_name VARCHAR(64) COMMENT '业主姓名',
    status VARCHAR(10) DEFAULT '空置' COMMENT '状态：已入住/空置/未售',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_room (building, unit, room)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='房屋信息表';

DROP TABLE IF EXISTS payment;
CREATE TABLE payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_id BIGINT COMMENT '业主ID',
    owner_name VARCHAR(64) COMMENT '业主姓名',
    building_info VARCHAR(128) COMMENT '楼栋信息',
    type VARCHAR(50) COMMENT '费用类型',
    amount DECIMAL(12,2) COMMENT '金额',
    period VARCHAR(20) COMMENT '缴费周期',
    deadline DATE COMMENT '截止日期',
    pay_time DATETIME COMMENT '缴费时间',
    status VARCHAR(10) DEFAULT '未缴费' COMMENT '状态：已缴费/未缴费/逾期',
    operator VARCHAR(64) COMMENT '操作人',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_owner_status (owner_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='缴费记录表';

DROP TABLE IF EXISTS repair;
CREATE TABLE repair (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(128) NOT NULL COMMENT '报修标题',
    applicant_name VARCHAR(64) COMMENT '申请人姓名',
    applicant_phone VARCHAR(20) COMMENT '申请人电话',
    building_info VARCHAR(128) COMMENT '楼栋信息',
    type VARCHAR(50) COMMENT '报修类型',
    description TEXT COMMENT '问题描述',
    priority VARCHAR(5) DEFAULT '中' COMMENT '优先级：高/中/低',
    status VARCHAR(10) DEFAULT '待处理' COMMENT '状态：待处理/处理中/已完成',
    images TEXT COMMENT '图片',
    handler VARCHAR(64) COMMENT '处理人',
    finish_time DATETIME COMMENT '完成时间',
    finish_remark TEXT COMMENT '完成备注',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报修记录表';

DROP TABLE IF EXISTS camera;
CREATE TABLE camera (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(128) NOT NULL COMMENT '摄像头名称',
    location VARCHAR(255) COMMENT '安装位置',
    type VARCHAR(50) COMMENT '类型',
    model VARCHAR(128) COMMENT '型号',
    ip VARCHAR(64) COMMENT 'IP地址',
    status TINYINT DEFAULT 1 COMMENT '状态 1在线 0离线',
    last_online DATETIME COMMENT '最后在线时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='摄像头表';

DROP TABLE IF EXISTS in_out_record;
CREATE TABLE in_out_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_name VARCHAR(128) COMMENT '设备名称',
    user_name VARCHAR(64) COMMENT '用户姓名',
    user_type VARCHAR(20) COMMENT '用户类型',
    pass_type VARCHAR(20) COMMENT '通行方式',
    pass_time DATETIME COMMENT '通行时间',
    direction VARCHAR(10) COMMENT '方向：进/出',
    status VARCHAR(20) COMMENT '状态',
    photo VARCHAR(255) COMMENT '照片',
    KEY idx_time (pass_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门禁通行记录表';

DROP TABLE IF EXISTS manual_record;
CREATE TABLE manual_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_name VARCHAR(128) COMMENT '设备名称',
    user_name VARCHAR(64) COMMENT '用户姓名',
    user_type VARCHAR(20) COMMENT '用户类型',
    id_card VARCHAR(20) COMMENT '身份证号',
    phone VARCHAR(20) COMMENT '手机号',
    reason VARCHAR(255) COMMENT '原因',
    pass_time DATETIME COMMENT '通行时间',
    direction VARCHAR(10) COMMENT '方向：进/出',
    operator VARCHAR(64) COMMENT '操作人'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='人工登记记录表';

DROP TABLE IF EXISTS visitor;
CREATE TABLE visitor (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    visitor_name VARCHAR(64) NOT NULL COMMENT '访客姓名',
    visitor_phone VARCHAR(20) COMMENT '访客电话',
    id_card VARCHAR(20) COMMENT '身份证号',
    visit_type VARCHAR(20) COMMENT '访问类型',
    visit_person VARCHAR(64) COMMENT '被访人',
    visit_building VARCHAR(128) COMMENT '访问楼栋',
    visit_reason VARCHAR(255) COMMENT '访问事由',
    visit_code VARCHAR(32) COMMENT '访客码',
    temp_qr VARCHAR(255) COMMENT '临时二维码',
    visit_time DATETIME COMMENT '访问时间',
    leave_time DATETIME COMMENT '离开时间',
    status VARCHAR(10) DEFAULT '访问中' COMMENT '状态：访问中/已离开',
    operator VARCHAR(64) COMMENT '操作人',
    KEY idx_code (visit_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='访客记录表';

DROP TABLE IF EXISTS face;
CREATE TABLE face (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    person_id BIGINT COMMENT '人员ID',
    name VARCHAR(64) COMMENT '姓名',
    user_type VARCHAR(20) COMMENT '用户类型',
    building VARCHAR(20) COMMENT '楼栋',
    face_id VARCHAR(64) COMMENT '人脸ID',
    face_img VARCHAR(255) COMMENT '人脸图片',
    register_time DATETIME COMMENT '注册时间',
    status TINYINT DEFAULT 1 COMMENT '状态 1启用 0停用',
    last_use_time DATETIME COMMENT '最后使用时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='人脸信息表';

INSERT INTO sys_user (id, username, password, nickname, name, email, phone, status, avatar) VALUES
(1, 'admin', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '超级管理员', '系统管理员', 'admin@lfc.com', '13800138000', 1, NULL);

INSERT INTO sys_role (id, name, code, description, status, user_count) VALUES
(1, '超级管理员', 'ROLE_ADMIN', '拥有所有权限', 1, 1),
(2, '物业管理员', 'ROLE_PROPERTY', '物业管理权限', 1, 0),
(3, '保安人员', 'ROLE_SECURITY', '门禁安全权限', 1, 0),
(4, '财务人员', 'ROLE_FINANCE', '财务收费权限', 1, 0),
(5, '普通用户', 'ROLE_USER', '普通住户权限', 1, 0);

INSERT INTO sys_menu (id, name, path, component, redirect, permission, type, icon, sort, parent_id, visible, status) VALUES
(1, '首页概览', '/dashboard', 'dashboard/index', NULL, NULL, 1, 'Dashboard', 1, 0, 1, 1),
(2, '系统管理', '/system', NULL, '/system/user', NULL, 1, 'Setting', 2, 0, 1, 1),
(3, '用户管理', '/system/user', 'system/user/index', NULL, 'system:user:list', 2, 'User', 1, 2, 1, 1),
(4, '角色管理', '/system/role', 'system/role/index', NULL, 'system:role:list', 2, 'UserFilled', 2, 2, 1, 1),
(5, '菜单管理', '/system/menu', 'system/menu/index', NULL, 'system:menu:list', 2, 'Menu', 3, 2, 1, 1),
(6, '操作日志', '/system/log', 'system/log/index', NULL, 'system:log:list', 2, 'Document', 4, 2, 1, 1),
(7, '物业管理', '/property', NULL, '/property/resident', NULL, 1, 'OfficeBuilding', 3, 0, 1, 1),
(8, '住户管理', '/property/resident', 'property/resident/index', NULL, 'property:resident:list', 2, 'User', 1, 7, 1, 1),
(9, '房屋管理', '/property/house', 'property/house/index', NULL, 'property:house:list', 2, 'HomeFilled', 2, 7, 1, 1),
(10, '缴费管理', '/property/payment', 'property/payment/index', NULL, 'property:payment:list', 2, 'Money', 3, 7, 1, 1),
(11, '报修管理', '/property/repair', 'property/repair/index', NULL, 'property:repair:list', 2, 'Tools', 4, 7, 1, 1),
(12, '门禁管理', '/access', NULL, '/access/device', NULL, 1, 'Lock', 4, 0, 1, 1),
(13, '设备管理', '/access/device', 'access/device/index', NULL, 'access:device:list', 2, 'Camera', 1, 12, 1, 1),
(14, '通行记录', '/access/record', 'access/record/index', NULL, 'access:record:list', 2, 'Tickets', 2, 12, 1, 1),
(15, '访客管理', '/access/visitor', 'access/visitor/index', NULL, 'access:visitor:list', 2, 'Avatar', 3, 12, 1, 1),
(16, '人脸管理', '/access/face', 'access/face/index', NULL, 'access:face:list', 2, 'View', 4, 12, 1, 1),
(17, '新增用户', NULL, NULL, NULL, 'system:user:add', 3, NULL, 1, 3, 0, 1),
(18, '编辑用户', NULL, NULL, NULL, 'system:user:edit', 3, NULL, 2, 3, 0, 1),
(19, '删除用户', NULL, NULL, NULL, 'system:user:delete', 3, NULL, 3, 3, 0, 1),
(20, '新增角色', NULL, NULL, NULL, 'system:role:add', 3, NULL, 1, 4, 0, 1),
(21, '编辑角色', NULL, NULL, NULL, 'system:role:edit', 3, NULL, 2, 4, 0, 1),
(22, '删除角色', NULL, NULL, NULL, 'system:role:delete', 3, NULL, 3, 4, 0, 1),
(23, '新增菜单', NULL, NULL, NULL, 'system:menu:add', 3, NULL, 1, 5, 0, 1),
(24, '编辑菜单', NULL, NULL, NULL, 'system:menu:edit', 3, NULL, 2, 5, 0, 1),
(25, '删除菜单', NULL, NULL, NULL, 'system:menu:delete', 3, NULL, 3, 5, 0, 1),
(26, '新增住户', NULL, NULL, NULL, 'property:resident:add', 3, NULL, 1, 8, 0, 1),
(27, '编辑住户', NULL, NULL, NULL, 'property:resident:edit', 3, NULL, 2, 8, 0, 1),
(28, '删除住户', NULL, NULL, NULL, 'property:resident:delete', 3, NULL, 3, 8, 0, 1),
(29, '新增房屋', NULL, NULL, NULL, 'property:house:add', 3, NULL, 1, 9, 0, 1),
(30, '编辑房屋', NULL, NULL, NULL, 'property:house:edit', 3, NULL, 2, 9, 0, 1),
(31, '删除房屋', NULL, NULL, NULL, 'property:house:delete', 3, NULL, 3, 9, 0, 1),
(32, '新增缴费', NULL, NULL, NULL, 'property:payment:add', 3, NULL, 1, 10, 0, 1),
(33, '编辑缴费', NULL, NULL, NULL, 'property:payment:edit', 3, NULL, 2, 10, 0, 1),
(34, '删除缴费', NULL, NULL, NULL, 'property:payment:delete', 3, NULL, 3, 10, 0, 1),
(35, '新增报修', NULL, NULL, NULL, 'property:repair:add', 3, NULL, 1, 11, 0, 1),
(36, '编辑报修', NULL, NULL, NULL, 'property:repair:edit', 3, NULL, 2, 11, 0, 1),
(37, '删除报修', NULL, NULL, NULL, 'property:repair:delete', 3, NULL, 3, 11, 0, 1),
(38, '新增设备', NULL, NULL, NULL, 'access:device:add', 3, NULL, 1, 13, 0, 1),
(39, '编辑设备', NULL, NULL, NULL, 'access:device:edit', 3, NULL, 2, 13, 0, 1),
(40, '删除设备', NULL, NULL, NULL, 'access:device:delete', 3, NULL, 3, 13, 0, 1),
(41, '新增访客', NULL, NULL, NULL, 'access:visitor:add', 3, NULL, 1, 15, 0, 1),
(42, '编辑访客', NULL, NULL, NULL, 'access:visitor:edit', 3, NULL, 2, 15, 0, 1),
(43, '删除访客', NULL, NULL, NULL, 'access:visitor:delete', 3, NULL, 3, 15, 0, 1),
(44, '新增人脸', NULL, NULL, NULL, 'access:face:add', 3, NULL, 1, 16, 0, 1),
(45, '编辑人脸', NULL, NULL, NULL, 'access:face:edit', 3, NULL, 2, 16, 0, 1),
(46, '删除人脸', NULL, NULL, NULL, 'access:face:delete', 3, NULL, 3, 16, 0, 1),
(47, '小区地图', '/property/map', 'property/map/index', NULL, 'property:map:view', 2, 'Location', 5, 7, 1, 1);

-- 物业管理-人脸识别菜单（动态ID，不存在才插入）
INSERT INTO sys_menu (id, name, path, component, redirect, permission, type, icon, sort, parent_id, visible, status)
SELECT
  (SELECT IFNULL(MAX(id), 0) + 1 FROM (SELECT id FROM sys_menu) AS t1) AS id,
  '人脸识别',
  '/property/facerecognize',
  'property/facerecognize/index',
  NULL,
  'property:facerecognize:view',
  2,
  'View',
  6,
  7,
  1,
  1
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM sys_menu WHERE path = '/property/facerecognize' OR (name = '人脸识别' AND parent_id = 7)
);

INSERT INTO sys_user_role (id, user_id, role_id) VALUES
(1, 1, 1);

-- 超级管理员(role_id=1)：全量菜单
INSERT INTO sys_role_menu (id, role_id, menu_id) VALUES
(1,1,1),(2,1,2),(3,1,3),(4,1,4),(5,1,5),(6,1,6),(7,1,7),(8,1,8),(9,1,9),(10,1,10),
(11,1,11),(12,1,12),(13,1,13),(14,1,14),(15,1,15),(16,1,16),(17,1,17),(18,1,18),(19,1,19),(20,1,20),
(21,1,21),(22,1,22),(23,1,23),(24,1,24),(25,1,25),(26,1,26),(27,1,27),(28,1,28),(29,1,29),(30,1,30),
(31,1,31),(32,1,32),(33,1,33),(34,1,34),(35,1,35),(36,1,36),(37,1,37),(38,1,38),(39,1,39),(40,1,40),
(41,1,41),(42,1,42),(43,1,43),(44,1,44),(45,1,45),(46,1,46),(47,1,47);

-- 超级管理员：授权人脸识别（若菜单已插入）
INSERT INTO sys_role_menu (id, role_id, menu_id)
SELECT
  (SELECT IFNULL(MAX(id), 0) + 1 FROM (SELECT id FROM sys_role_menu) AS tsrm1) AS id,
  1,
  (SELECT id FROM sys_menu WHERE path = '/property/facerecognize' LIMIT 1) AS menu_id
FROM DUAL
WHERE EXISTS (SELECT 1 FROM sys_menu WHERE path = '/property/facerecognize')
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_menu rm
    WHERE rm.role_id = 1
      AND rm.menu_id = (SELECT id FROM sys_menu WHERE path = '/property/facerecognize' LIMIT 1)
  );

-- 物业管理员(role_id=2)：首页 + 物业管理(全部子菜单+按钮)
INSERT INTO sys_role_menu (id, role_id, menu_id) VALUES
(100,2,1),
(101,2,7),(102,2,8),(103,2,9),(104,2,10),(105,2,11),(106,2,47),
(107,2,26),(108,2,27),(109,2,28),
(110,2,29),(111,2,30),(112,2,31),
(113,2,32),(114,2,33),(115,2,34),
(116,2,35),(117,2,36),(118,2,37);

-- 物业管理员：授权人脸识别（若菜单已插入）
INSERT INTO sys_role_menu (id, role_id, menu_id)
SELECT
  (SELECT IFNULL(MAX(id), 0) + 1 FROM (SELECT id FROM sys_role_menu) AS tsrm2) AS id,
  2,
  (SELECT id FROM sys_menu WHERE path = '/property/facerecognize' LIMIT 1) AS menu_id
FROM DUAL
WHERE EXISTS (SELECT 1 FROM sys_menu WHERE path = '/property/facerecognize')
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_menu rm
    WHERE rm.role_id = 2
      AND rm.menu_id = (SELECT id FROM sys_menu WHERE path = '/property/facerecognize' LIMIT 1)
  );

-- 保安人员(role_id=3)：首页 + 门禁管理(全部子菜单+按钮)
INSERT INTO sys_role_menu (id, role_id, menu_id) VALUES
(200,3,1),
(201,3,12),(202,3,13),(203,3,14),(204,3,15),(205,3,16),
(206,3,38),(207,3,39),(208,3,40),
(209,3,41),(210,3,42),(211,3,43),
(212,3,44),(213,3,45),(214,3,46);

-- 财务人员(role_id=4)：首页 + 物业管理(房屋、缴费子菜单+缴费按钮)
INSERT INTO sys_role_menu (id, role_id, menu_id) VALUES
(300,4,1),
(301,4,7),(302,4,9),(303,4,10),
(304,4,32),(305,4,33),(306,4,34);

-- 普通用户(role_id=5)：仅首页
INSERT INTO sys_role_menu (id, role_id, menu_id) VALUES
(400,5,1);

-- 补充示例用户账号（默认密码均为 123456）
INSERT INTO sys_user (id, username, password, nickname, name, email, phone, status, avatar) VALUES
(2, 'wuye', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '物业小王', '王物业', 'wuye@lfc.com', '13800138002', 1, NULL),
(3, 'baoan', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '保安小李', '李保安', 'baoan@lfc.com', '13800138003', 1, NULL),
(4, 'caiwu', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '财务小张', '张财务', 'caiwu@lfc.com', '13800138004', 1, NULL),
(5, 'zhuhu', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '住户小刘', '刘住户', 'zhuhu@lfc.com', '13800138005', 1, NULL);

-- 为示例用户分配角色
INSERT INTO sys_user_role (id, user_id, role_id) VALUES
(2, 2, 2),
(3, 3, 3),
(4, 4, 4),
(5, 5, 5);

INSERT INTO community (id, name, address, area, building_count, house_count, resident_count, contact_phone, description, longitude, latitude) VALUES
(1, '阳光花园小区', '北京市朝阳区阳光路100号', 50000.00, 8, 320, 256, '010-88888888', '阳光花园小区是一个现代化的高档住宅小区，环境优美，配套设施完善。', 116.4076900, 39.9094300);

INSERT INTO person (id, name, gender, age, phone, id_card, building, unit, room, household_size, move_in_date, avatar, face_id, status) VALUES
(1, '张伟', '男', 35, '13811110001', '110101199001010001', '1栋', '1单元', '101', 3, '2020-03-15', NULL, 'FACE0000000001', 1),
(2, '李娜', '女', 32, '13811110002', '110101199205120002', '1栋', '1单元', '102', 2, '2020-05-20', NULL, 'FACE0000000002', 1),
(3, '王强', '男', 40, '13811110003', '110101198508200003', '2栋', '2单元', '201', 4, '2019-09-10', NULL, 'FACE0000000003', 1),
(4, '刘洋', '女', 28, '13811110004', '110101199603150004', '2栋', '2单元', '202', 2, '2021-01-08', NULL, 'FACE0000000004', 1),
(5, '陈明', '男', 45, '13811110005', '110101198011080005', '3栋', '1单元', '301', 5, '2018-06-25', NULL, 'FACE0000000005', 1),
(6, '赵丽', '女', 38, '13811110006', '110101198707220006', '3栋', '1单元', '302', 3, '2020-11-30', NULL, 'FACE0000000006', 1),
(7, '孙浩', '男', 30, '13811110007', '110101199412180007', '4栋', '2单元', '401', 1, '2022-02-14', NULL, 'FACE0000000007', 1),
(8, '周敏', '女', 33, '13811110008', '110101199109050008', '4栋', '2单元', '402', 3, '2021-08-20', NULL, 'FACE0000000008', 1);

INSERT INTO house (id, building, unit, room, area, type, floor, total_floor, owner_id, owner_name, status) VALUES
(1, '1栋', '1单元', '101', 120.50, '三室两厅', 1, 18, 1, '张伟', '已入住'),
(2, '1栋', '1单元', '102', 95.80, '两室一厅', 1, 18, 2, '李娜', '已入住'),
(3, '1栋', '2单元', '101', 110.00, '三室一厅', 1, 18, NULL, NULL, '空置'),
(4, '1栋', '2单元', '102', 88.50, '两室一厅', 1, 18, NULL, NULL, '未售'),
(5, '2栋', '2单元', '201', 135.00, '四室两厅', 2, 24, 3, '王强', '已入住'),
(6, '2栋', '2单元', '202', 100.00, '两室两厅', 2, 24, 4, '刘洋', '已入住'),
(7, '3栋', '1单元', '301', 150.00, '四室两厅', 3, 28, 5, '陈明', '已入住'),
(8, '3栋', '1单元', '302', 105.50, '三室一厅', 3, 28, 6, '赵丽', '已入住'),
(9, '4栋', '2单元', '401', 85.00, '两室一厅', 4, 20, 7, '孙浩', '已入住'),
(10, '4栋', '2单元', '402', 115.00, '三室两厅', 4, 20, 8, '周敏', '已入住');

INSERT INTO payment (id, owner_id, owner_name, building_info, type, amount, period, deadline, pay_time, status, operator) VALUES
(1, 1, '张伟', '1栋1单元101', '物业费', 1500.00, '2026年上半年', '2026-06-30', '2026-05-10 10:30:00', '已缴费', 'admin'),
(2, 2, '李娜', '1栋1单元102', '物业费', 1200.00, '2026年上半年', '2026-06-30', NULL, '未缴费', NULL),
(3, 3, '王强', '2栋2单元201', '物业费', 1800.00, '2026年上半年', '2026-06-30', '2026-04-20 14:20:00', '已缴费', 'admin'),
(4, 4, '刘洋', '2栋2单元202', '物业费', 1300.00, '2026年上半年', '2026-06-30', NULL, '未缴费', NULL),
(5, 5, '陈明', '3栋1单元301', '物业费', 2000.00, '2026年上半年', '2026-06-30', '2026-05-28 09:15:00', '已缴费', 'admin'),
(6, 6, '赵丽', '3栋1单元302', '物业费', 1400.00, '2026年上半年', '2026-06-30', NULL, '逾期', NULL),
(7, 1, '张伟', '1栋1单元101', '停车费', 600.00, '2026年Q2', '2026-07-15', NULL, '未缴费', NULL),
(8, 3, '王强', '2栋2单元201', '停车费', 600.00, '2026年Q2', '2026-07-15', '2026-06-18 16:40:00', '已缴费', 'admin'),
(9, 5, '陈明', '3栋1单元301', '水费', 180.00, '2026年5月', '2026-06-20', '2026-06-15 11:00:00', '已缴费', 'admin'),
(10, 1, '张伟', '1栋1单元101', '电费', 320.00, '2026年5月', '2026-06-20', NULL, '逾期', NULL);

INSERT INTO repair (id, title, applicant_name, applicant_phone, building_info, type, description, priority, status, images, handler, finish_time, finish_remark) VALUES
(1, '客厅灯不亮', '张伟', '13811110001', '1栋1单元101', '水电维修', '客厅主灯开关没反应，可能是线路问题', '高', '已完成', NULL, '李师傅', '2026-06-25 15:30:00', '已更换开关，线路正常'),
(2, '卫生间漏水', '李娜', '13811110002', '1栋1单元102', '水电维修', '卫生间淋浴区墙角有渗水现象', '高', '处理中', NULL, '王师傅', NULL, NULL),
(3, '电梯异响', '王强', '13811110003', '2栋2单元', '公共设施', '2栋2单元电梯运行时有异响', '中', '待处理', NULL, NULL, NULL, NULL),
(4, '空调不制冷', '刘洋', '13811110004', '2栋2单元202', '家电维修', '卧室空调开机后不制冷，需要检修', '中', '已完成', NULL, '赵师傅', '2026-06-28 11:20:00', '已加氟，制冷正常'),
(5, '水龙头漏水', '陈明', '13811110005', '3栋1单元301', '水电维修', '厨房水龙头关不紧，滴水严重', '低', '待处理', NULL, NULL, NULL, NULL),
(6, '门锁损坏', '赵丽', '13811110006', '3栋1单元302', '门窗维修', '入户门锁芯损坏，需要更换', '高', '处理中', NULL, '孙师傅', NULL, NULL),
(7, '墙面掉皮', '孙浩', '13811110007', '4栋2单元401', '土建维修', '次卧墙面受潮掉皮', '低', '待处理', NULL, NULL, NULL, NULL),
(8, '窗户关不严', '周敏', '13811110008', '4栋2单元402', '门窗维修', '阳台窗户密封条老化，漏风', '中', '已完成', NULL, '钱师傅', '2026-06-30 10:00:00', '已更换密封条');

INSERT INTO camera (id, name, location, type, model, ip, status, last_online) VALUES
(1, '大门摄像头', '小区正门入口', '高清枪机', 'HK-DS2CD2T47', '192.168.1.101', 1, '2026-07-02 13:00:00'),
(2, '后门摄像头', '小区后门出口', '高清枪机', 'HK-DS2CD2T47', '192.168.1.102', 1, '2026-07-02 13:00:00'),
(3, '1栋大厅摄像头', '1栋1楼大厅', '半球摄像头', 'HK-DS2CD1345', '192.168.1.103', 1, '2026-07-02 13:00:00'),
(4, '2栋大厅摄像头', '2栋1楼大厅', '半球摄像头', 'HK-DS2CD1345', '192.168.1.104', 1, '2026-07-02 13:00:00'),
(5, '车库入口摄像头', '地下车库入口', '高清枪机', 'HK-DS2CD2T47', '192.168.1.105', 1, '2026-07-02 13:00:00'),
(6, '车库出口摄像头', '地下车库出口', '高清枪机', 'HK-DS2CD2T47', '192.168.1.106', 0, '2026-07-01 22:30:00'),
(7, '健身区摄像头', '小区健身活动区', '球型摄像头', 'HK-DS2DC4223', '192.168.1.107', 1, '2026-07-02 13:00:00'),
(8, '3栋门口摄像头', '3栋单元门口', '半球摄像头', 'HK-DS2CD1345', '192.168.1.108', 1, '2026-07-02 13:00:00');

INSERT INTO visitor (id, visitor_name, visitor_phone, id_card, visit_type, visit_person, visit_building, visit_reason, visit_code, temp_qr, visit_time, leave_time, status, operator) VALUES
(1, '吴小朋', '13911111101', '110101199501011101', '亲友访问', '张伟', '1栋1单元101', '朋友聚会', 'V20260701001', NULL, '2026-07-01 10:00:00', '2026-07-01 18:00:00', '已离开', '保安-刘队'),
(2, '郑经理', '13911111102', '110101198002021102', '业务访问', '陈明', '3栋1单元301', '商务洽谈', 'V20260701002', NULL, '2026-07-01 14:00:00', '2026-07-01 16:30:00', '已离开', '保安-刘队'),
(3, '外卖员-王', '13911111103', NULL, '外卖配送', '刘洋', '2栋2单元202', '配送外卖', 'V20260702001', NULL, '2026-07-02 08:30:00', '2026-07-02 08:50:00', '已离开', '保安-张队'),
(4, '快递员-李', '13911111104', NULL, '快递派送', '赵丽', '3栋1单元302', '送快递', 'V20260702002', NULL, '2026-07-02 10:15:00', '2026-07-02 10:45:00', '已离开', '保安-张队'),
(5, '房东-钱', '13911111105', '110101197803031105', '看房访问', NULL, '1栋2单元101', '房屋出租看房', 'V20260702003', NULL, '2026-07-02 11:00:00', NULL, '访问中', '保安-李队');

INSERT INTO face (id, person_id, name, user_type, building, face_id, face_img, register_time, status, last_use_time) VALUES
(1, 1, '张伟', '住户', '1栋', 'FACE0000000001', '/face/face_1.jpg', '2020-03-15 10:00:00', 1, '2026-07-02 08:00:00'),
(2, 2, '李娜', '住户', '1栋', 'FACE0000000002', '/face/face_2.jpg', '2020-05-20 11:00:00', 1, '2026-07-01 19:30:00'),
(3, 3, '王强', '住户', '2栋', 'FACE0000000003', '/face/face_3.jpg', '2019-09-10 09:00:00', 1, '2026-07-02 07:45:00'),
(4, 4, '刘洋', '住户', '2栋', 'FACE0000000004', '/face/face_4.jpg', '2021-01-08 14:00:00', 1, '2026-07-01 22:00:00'),
(5, 5, '陈明', '住户', '3栋', 'FACE0000000005', '/face/face_5.jpg', '2018-06-25 10:00:00', 1, '2026-07-02 09:00:00'),
(6, 6, '赵丽', '住户', '3栋', 'FACE0000000006', '/face/face_6.jpg', '2020-11-30 16:00:00', 1, '2026-06-30 18:20:00'),
(7, 7, '孙浩', '住户', '4栋', 'FACE0000000007', '/face/face_7.jpg', '2022-02-14 13:00:00', 1, '2026-07-02 11:30:00'),
(8, 8, '周敏', '住户', '4栋', 'FACE0000000008', '/face/face_8.jpg', '2021-08-20 15:00:00', 1, '2026-07-01 20:10:00');

INSERT INTO in_out_record (id, device_name, user_name, user_type, pass_type, pass_time, direction, status, photo) VALUES
(1, '正门门禁', '张伟', '住户', '人脸识别', '2026-07-02 08:00:00', '出', '成功', NULL),
(2, '正门门禁', '王强', '住户', '刷卡', '2026-07-02 07:45:00', '出', '成功', NULL),
(3, '正门门禁', '陈明', '住户', '人脸识别', '2026-07-02 09:00:00', '出', '成功', NULL),
(4, '2栋单元门', '刘洋', '住户', '人脸识别', '2026-07-01 22:00:00', '进', '成功', NULL),
(5, '1栋单元门', '张伟', '住户', '人脸识别', '2026-07-02 18:30:00', '进', '成功', NULL),
(6, '3栋单元门', '孙浩', '住户', '刷卡', '2026-07-02 11:30:00', '出', '成功', NULL),
(7, '4栋单元门', '周敏', '住户', '人脸识别', '2026-07-01 20:10:00', '进', '成功', NULL),
(8, '后门门禁', '外卖员-王', '访客', '访客码', '2026-07-02 08:35:00', '进', '成功', NULL),
(9, '后门门禁', '外卖员-王', '访客', '访客码', '2026-07-02 08:50:00', '出', '成功', NULL),
(10, '正门门禁', '快递员-李', '访客', '访客码', '2026-07-02 10:20:00', '进', '成功', NULL),
(11, '正门门禁', '快递员-李', '访客', '访客码', '2026-07-02 10:45:00', '出', '成功', NULL),
(12, '正门门禁', '房东-钱', '访客', '访客码', '2026-07-02 11:05:00', '进', '成功', NULL),
(13, '3栋单元门', '赵丽', '住户', '人脸识别', '2026-06-30 18:20:00', '进', '成功', NULL),
(14, '1栋单元门', '李娜', '住户', '人脸识别', '2026-07-01 19:30:00', '进', '成功', NULL);

INSERT INTO manual_record (id, device_name, user_name, user_type, id_card, phone, reason, pass_time, direction, operator) VALUES
(1, '正门保安岗', '陌生访客A', '访客', NULL, '13900001234', '找人未预约，打电话确认后进', '2026-07-01 15:20:00', '进', '保安-刘队'),
(2, '正门保安岗', '陌生访客A', '访客', NULL, '13900001234', '离开', '2026-07-01 17:50:00', '出', '保安-刘队'),
(3, '后门保安岗', '装修工人甲', '施工人员', '110101199001010099', '13900005678', '3栋装修施工', '2026-07-02 08:00:00', '进', '保安-张队'),
(4, '正门保安岗', '搬家人员', '访客', NULL, '13900009999', '1栋搬家', '2026-06-30 09:00:00', '进', '保安-李队'),
(5, '正门保安岗', '搬家人员', '访客', NULL, '13900009999', '搬家完成离开', '2026-06-30 20:00:00', '出', '保安-李队');
