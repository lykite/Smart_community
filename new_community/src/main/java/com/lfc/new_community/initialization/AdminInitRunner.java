package com.lfc.new_community.initialization;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lfc.new_community.entity.User;
import com.lfc.new_community.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminInitRunner implements ApplicationRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try {
            LambdaQueryWrapper<User> qw = new LambdaQueryWrapper<>();
            qw.eq(User::getUsername, "admin");
            User admin = userMapper.selectOne(qw);
            String encodedPassword = passwordEncoder.encode("123456");
            if (admin == null) {
                User u = new User();
                u.setId(1L);
                u.setUsername("admin");
                u.setPassword(encodedPassword);
                u.setNickname("超级管理员");
                u.setName("系统管理员");
                u.setEmail("admin@lfc.com");
                u.setPhone("13800138000");
                u.setStatus(1);
                u.setDeleted(0);
                userMapper.insert(u);
                log.info("初始化超级管理员成功: admin / 123456");
            } else {
                boolean matches = false;
                try {
                    matches = passwordEncoder.matches("123456", admin.getPassword());
                } catch (Exception ignored) {}
                if (!matches) {
                    User update = new User();
                    update.setId(admin.getId());
                    update.setPassword(encodedPassword);
                    userMapper.updateById(update);
                    log.info("重置超级管理员密码成功: admin / 123456");
                } else {
                    log.info("超级管理员密码正常: admin / 123456");
                }
            }
        } catch (Exception e) {
            log.warn("初始化超级管理员失败（可能数据库/表未就绪）: {}", e.getMessage());
        }

        try {
            String ddl = """
                CREATE TABLE IF NOT EXISTS operation_log (
                    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(100) DEFAULT NULL COMMENT '操作人',
                    operation VARCHAR(200) DEFAULT NULL COMMENT '操作名称',
                    type INT DEFAULT NULL COMMENT '操作类型',
                    ip VARCHAR(64) DEFAULT NULL COMMENT 'IP地址',
                    method VARCHAR(16) DEFAULT NULL COMMENT '请求方法',
                    uri VARCHAR(500) DEFAULT NULL COMMENT '请求URI',
                    params TEXT COMMENT '请求参数',
                    status INT DEFAULT NULL COMMENT '状态(1成功 0失败)',
                    cost BIGINT DEFAULT NULL COMMENT '耗时(ms)',
                    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
                    INDEX idx_username(username),
                    INDEX idx_create_time(create_time),
                    INDEX idx_status(status)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='操作日志';
                """;
            jdbcTemplate.execute(ddl);
            log.info("operation_log 表初始化成功（不存在则创建，已存在则跳过）");
        } catch (Exception e) {
            log.warn("初始化 operation_log 表失败: {}", e.getMessage());
        }

        String[] allTables = new String[] {
            """
            CREATE TABLE IF NOT EXISTS sys_user (
                id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                username VARCHAR(64) NOT NULL COMMENT '登录名',
                password VARCHAR(200) NOT NULL COMMENT '密码(BCrypt)',
                nickname VARCHAR(100) DEFAULT NULL COMMENT '昵称',
                name VARCHAR(100) DEFAULT NULL COMMENT '真实姓名',
                email VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
                phone VARCHAR(32) DEFAULT NULL COMMENT '手机号',
                status INT DEFAULT 1 COMMENT '状态(1启用 0禁用)',
                avatar VARCHAR(500) DEFAULT NULL COMMENT '头像',
                deleted INT DEFAULT 0 COMMENT '逻辑删除(1删 0未删)',
                create_time DATETIME DEFAULT NULL COMMENT '创建时间',
                update_time DATETIME DEFAULT NULL COMMENT '更新时间',
                UNIQUE KEY uk_username(username),
                INDEX idx_phone(phone),
                INDEX idx_deleted(deleted)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='系统用户';
            """,
            """
            CREATE TABLE IF NOT EXISTS sys_role (
                id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(100) NOT NULL COMMENT '角色名称',
                code VARCHAR(100) NOT NULL COMMENT '角色编码',
                description VARCHAR(500) DEFAULT NULL COMMENT '描述',
                status INT DEFAULT 1 COMMENT '状态(1启用 0禁用)',
                deleted INT DEFAULT 0 COMMENT '逻辑删除(1删 0未删)',
                create_time DATETIME DEFAULT NULL COMMENT '创建时间',
                update_time DATETIME DEFAULT NULL COMMENT '更新时间',
                UNIQUE KEY uk_code(code),
                INDEX idx_deleted(deleted)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='系统角色';
            """,
            """
            CREATE TABLE IF NOT EXISTS sys_menu (
                id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
                name VARCHAR(100) NOT NULL COMMENT '菜单名称',
                path VARCHAR(200) DEFAULT NULL COMMENT '路由路径/菜单编码',
                component VARCHAR(500) DEFAULT NULL COMMENT '组件路径',
                icon VARCHAR(100) DEFAULT NULL COMMENT '图标',
                type INT DEFAULT 1 COMMENT '类型(1目录 2菜单 3按钮)',
                permission VARCHAR(200) DEFAULT NULL COMMENT '权限标识',
                sort INT DEFAULT 0 COMMENT '排序',
                visible INT DEFAULT 1 COMMENT '是否显示(1显示 0隐藏)',
                status INT DEFAULT 1 COMMENT '状态(1启用 0禁用)',
                deleted INT DEFAULT 0 COMMENT '逻辑删除',
                create_time DATETIME DEFAULT NULL COMMENT '创建时间',
                update_time DATETIME DEFAULT NULL COMMENT '更新时间',
                INDEX idx_parent(parent_id),
                INDEX idx_type(type)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='系统菜单';
            """,
            """
            CREATE TABLE IF NOT EXISTS sys_user_role (
                id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                user_id BIGINT NOT NULL COMMENT '用户ID',
                role_id BIGINT NOT NULL COMMENT '角色ID',
                INDEX idx_user(user_id),
                INDEX idx_role(role_id)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户-角色关联';
            """,
            """
            CREATE TABLE IF NOT EXISTS sys_role_menu (
                id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                role_id BIGINT NOT NULL COMMENT '角色ID',
                menu_id BIGINT NOT NULL COMMENT '菜单ID',
                INDEX idx_role(role_id),
                INDEX idx_menu(menu_id)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色-菜单关联';
            """,
            """
            CREATE TABLE IF NOT EXISTS person (
                id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(100) NOT NULL COMMENT '姓名',
                gender VARCHAR(16) DEFAULT NULL COMMENT '性别',
                age INT DEFAULT NULL COMMENT '年龄',
                phone VARCHAR(32) DEFAULT NULL COMMENT '手机号',
                id_card VARCHAR(32) DEFAULT NULL COMMENT '身份证号',
                building VARCHAR(32) DEFAULT NULL COMMENT '栋号',
                unit VARCHAR(32) DEFAULT NULL COMMENT '单元号',
                room VARCHAR(32) DEFAULT NULL COMMENT '房号',
                household_size INT DEFAULT 1 COMMENT '居住人数',
                move_in_date DATE DEFAULT NULL COMMENT '入住日期',
                avatar VARCHAR(500) DEFAULT NULL COMMENT '头像',
                face_id VARCHAR(128) DEFAULT NULL COMMENT '人脸库ID',
                status INT DEFAULT 1 COMMENT '状态',
                deleted INT DEFAULT 0 COMMENT '逻辑删除',
                create_time DATETIME DEFAULT NULL COMMENT '创建时间',
                update_time DATETIME DEFAULT NULL COMMENT '更新时间',
                INDEX idx_name(name),
                INDEX idx_phone(phone),
                INDEX idx_building(building, unit, room),
                INDEX idx_deleted(deleted)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='住户档案';
            """,
            """
            CREATE TABLE IF NOT EXISTS house (
                id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                building VARCHAR(32) NOT NULL COMMENT '栋号',
                unit VARCHAR(32) DEFAULT NULL COMMENT '单元号',
                floor INT DEFAULT NULL COMMENT '楼层',
                room VARCHAR(32) NOT NULL COMMENT '房号',
                type VARCHAR(32) DEFAULT NULL COMMENT '户型',
                area DECIMAL(10,2) DEFAULT NULL COMMENT '建筑面积',
                house_status VARCHAR(32) DEFAULT NULL COMMENT '房屋状态(空置/自住/出租)',
                deleted INT DEFAULT 0 COMMENT '逻辑删除',
                create_time DATETIME DEFAULT NULL COMMENT '创建时间',
                update_time DATETIME DEFAULT NULL COMMENT '更新时间',
                UNIQUE KEY uk_room(building, unit, room),
                INDEX idx_deleted(deleted)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='房屋管理';
            """,
            """
            CREATE TABLE IF NOT EXISTS payment (
                id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                building VARCHAR(32) NOT NULL COMMENT '栋号',
                unit VARCHAR(32) DEFAULT NULL COMMENT '单元号',
                room VARCHAR(32) NOT NULL COMMENT '房号',
                type VARCHAR(32) NOT NULL COMMENT '费用类型(物业费/水费/电费等)',
                amount DECIMAL(12,2) NOT NULL COMMENT '金额',
                description VARCHAR(500) DEFAULT NULL COMMENT '说明',
                status VARCHAR(32) DEFAULT '未缴费' COMMENT '缴费状态(未缴费/已缴费)',
                pay_time DATETIME DEFAULT NULL COMMENT '缴费时间',
                deadline DATE DEFAULT NULL COMMENT '缴费截止',
                payer VARCHAR(100) DEFAULT NULL COMMENT '缴费人',
                deleted INT DEFAULT 0 COMMENT '逻辑删除',
                create_time DATETIME DEFAULT NULL COMMENT '创建时间',
                update_time DATETIME DEFAULT NULL COMMENT '更新时间',
                INDEX idx_house(building, unit, room),
                INDEX idx_status(status),
                INDEX idx_deadline(deadline),
                INDEX idx_deleted(deleted)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='缴费管理';
            """,
            """
            CREATE TABLE IF NOT EXISTS repair (
                id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                title VARCHAR(200) NOT NULL COMMENT '报修标题',
                description TEXT COMMENT '问题描述',
                applicant_id BIGINT DEFAULT NULL COMMENT '申请人ID',
                applicant_name VARCHAR(100) DEFAULT NULL COMMENT '申请人姓名',
                applicant_phone VARCHAR(32) DEFAULT NULL COMMENT '申请人手机',
                house_no VARCHAR(100) DEFAULT NULL COMMENT '房屋编号',
                type VARCHAR(32) DEFAULT NULL COMMENT '报修类型',
                status VARCHAR(32) DEFAULT '待处理' COMMENT '状态(待处理/处理中/已完成/已取消)',
                handled_by VARCHAR(100) DEFAULT NULL COMMENT '处理人',
                result TEXT COMMENT '处理结果',
                photos VARCHAR(1000) DEFAULT NULL COMMENT '照片(逗号分隔)',
                deleted INT DEFAULT 0 COMMENT '逻辑删除',
                create_time DATETIME DEFAULT NULL COMMENT '创建时间',
                update_time DATETIME DEFAULT NULL COMMENT '更新时间',
                INDEX idx_status(status),
                INDEX idx_applicant(applicant_name),
                INDEX idx_create_time(create_time),
                INDEX idx_deleted(deleted)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='报修管理';
            """,
            """
            CREATE TABLE IF NOT EXISTS camera (
                id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(200) NOT NULL COMMENT '摄像头名称',
                location VARCHAR(500) DEFAULT NULL COMMENT '安装位置',
                stream_url VARCHAR(1000) DEFAULT NULL COMMENT '视频流地址',
                status INT DEFAULT 1 COMMENT '状态(1在线 0离线)',
                type VARCHAR(32) DEFAULT NULL COMMENT '设备类型',
                deleted INT DEFAULT 0 COMMENT '逻辑删除',
                create_time DATETIME DEFAULT NULL COMMENT '创建时间',
                update_time DATETIME DEFAULT NULL COMMENT '更新时间',
                INDEX idx_name(name),
                INDEX idx_status(status),
                INDEX idx_deleted(deleted)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='摄像头设备';
            """,
            """
            CREATE TABLE IF NOT EXISTS in_out_record (
                id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                user_id BIGINT DEFAULT NULL COMMENT '用户ID',
                user_name VARCHAR(100) DEFAULT NULL COMMENT '姓名',
                device_id BIGINT DEFAULT NULL COMMENT '设备ID',
                device_name VARCHAR(200) DEFAULT NULL COMMENT '门禁/设备名称',
                direction VARCHAR(16) DEFAULT NULL COMMENT '方向(进/出)',
                pass_type VARCHAR(32) DEFAULT NULL COMMENT '通行方式(人脸/刷卡/二维码/手动登记)',
                pass_time DATETIME DEFAULT NULL COMMENT '通行时间',
                photo VARCHAR(500) DEFAULT NULL COMMENT '抓拍图',
                deleted INT DEFAULT 0 COMMENT '逻辑删除',
                create_time DATETIME DEFAULT NULL COMMENT '创建时间',
                update_time DATETIME DEFAULT NULL COMMENT '更新时间',
                INDEX idx_user(user_id),
                INDEX idx_user_name(user_name),
                INDEX idx_device(device_id),
                INDEX idx_pass_time(pass_time),
                INDEX idx_deleted(deleted)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='通行记录';
            """,
            """
            CREATE TABLE IF NOT EXISTS face (
                id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                user_id BIGINT DEFAULT NULL COMMENT '关联用户ID',
                name VARCHAR(100) NOT NULL COMMENT '人员姓名',
                face_id VARCHAR(128) DEFAULT NULL COMMENT '人脸库ID',
                avatar VARCHAR(500) DEFAULT NULL COMMENT '人脸照片',
                deleted INT DEFAULT 0 COMMENT '逻辑删除',
                create_time DATETIME DEFAULT NULL COMMENT '创建时间',
                update_time DATETIME DEFAULT NULL COMMENT '更新时间',
                INDEX idx_name(name),
                INDEX idx_user(user_id),
                INDEX idx_deleted(deleted)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='人脸库';
            """,
            """
            CREATE TABLE IF NOT EXISTS visitor (
                id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                visitor_name VARCHAR(100) NOT NULL COMMENT '访客姓名',
                visitor_phone VARCHAR(32) DEFAULT NULL COMMENT '访客手机',
                id_card VARCHAR(32) DEFAULT NULL COMMENT '身份证号',
                visit_code VARCHAR(64) DEFAULT NULL COMMENT '访问码',
                temp_qr VARCHAR(128) DEFAULT NULL COMMENT '临时二维码',
                status VARCHAR(32) DEFAULT '访问中' COMMENT '状态(访问中/已离开)',
                visit_time DATETIME DEFAULT NULL COMMENT '来访时间',
                leave_time DATETIME DEFAULT NULL COMMENT '离开时间',
                deleted INT DEFAULT 0 COMMENT '逻辑删除',
                create_time DATETIME DEFAULT NULL COMMENT '创建时间',
                update_time DATETIME DEFAULT NULL COMMENT '更新时间',
                INDEX idx_name(visitor_name),
                INDEX idx_code(visit_code),
                INDEX idx_status(status),
                INDEX idx_visit_time(visit_time),
                INDEX idx_deleted(deleted)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='访客管理';
            """,
            """
            CREATE TABLE IF NOT EXISTS community (
                id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(200) NOT NULL COMMENT '小区名称',
                address VARCHAR(500) DEFAULT NULL COMMENT '地址',
                area DECIMAL(12,2) DEFAULT NULL COMMENT '占地面积(m2)',
                building_count INT DEFAULT 0 COMMENT '楼栋数',
                house_count INT DEFAULT 0 COMMENT '房屋数',
                resident_count INT DEFAULT 0 COMMENT '住户数',
                contact_phone VARCHAR(32) DEFAULT NULL COMMENT '联系电话',
                description VARCHAR(1000) DEFAULT NULL COMMENT '简介',
                deleted INT DEFAULT 0 COMMENT '逻辑删除',
                create_time DATETIME DEFAULT NULL COMMENT '创建时间',
                update_time DATETIME DEFAULT NULL COMMENT '更新时间'
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='小区信息';
            """,
            """
            CREATE TABLE IF NOT EXISTS manual_record (
                id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                device_name VARCHAR(200) DEFAULT NULL COMMENT '设备名称',
                user_name VARCHAR(100) DEFAULT NULL COMMENT '姓名',
                user_type VARCHAR(32) DEFAULT NULL COMMENT '身份类型',
                id_card VARCHAR(32) DEFAULT NULL COMMENT '身份证号',
                phone VARCHAR(32) DEFAULT NULL COMMENT '手机号',
                reason VARCHAR(500) DEFAULT NULL COMMENT '事由',
                pass_time DATETIME DEFAULT NULL COMMENT '通行时间',
                direction VARCHAR(16) DEFAULT NULL COMMENT '方向(进/出)',
                operator VARCHAR(100) DEFAULT NULL COMMENT '操作人',
                INDEX idx_name(user_name),
                INDEX idx_time(pass_time)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='人工通行登记';
            """
        };
        for (String ddl : allTables) {
            try {
                jdbcTemplate.execute(ddl);
            } catch (Exception e) {
                String tableName = "?";
                try {
                    int idx = ddl.indexOf("TABLE IF NOT EXISTS ");
                    if (idx >= 0) {
                        int start = idx + "TABLE IF NOT EXISTS ".length();
                        int end = ddl.indexOf(' ', start);
                        if (end > start) tableName = ddl.substring(start, end).trim();
                    }
                } catch (Exception ignored) {}
                log.warn("建表失败 {}: {}", tableName, e.getMessage());
            }
        }
        log.info("全部 16 张业务表 DDL 执行完成（不存在则创建，已存在则跳过）");
    }
}
