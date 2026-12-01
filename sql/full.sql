CREATE DATABASE IF NOT EXISTS reading_warning_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE reading_warning_system;

SET NAMES utf8mb4;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS recommendation_record;
DROP TABLE IF EXISTS warning_record;
DROP TABLE IF EXISTS student_profile;
DROP TABLE IF EXISTS borrow_record;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS book;
DROP TABLE IF EXISTS student;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE student (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    student_no VARCHAR(50) NOT NULL COMMENT '学号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender VARCHAR(10) COMMENT '性别',
    grade VARCHAR(20) COMMENT '年级',
    class_name VARCHAR(50) COMMENT '班级',
    status TINYINT DEFAULT 1 COMMENT '状态：1正常，0禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_student_student_no (student_no)
) COMMENT='学生表';

CREATE TABLE book (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    book_no VARCHAR(50) NOT NULL COMMENT '图书编号',
    book_name VARCHAR(100) NOT NULL COMMENT '图书名称',
    category VARCHAR(50) COMMENT '图书类别',
    author VARCHAR(50) COMMENT '作者',
    publisher VARCHAR(100) COMMENT '出版社',
    keywords VARCHAR(255) COMMENT '关键词',
    description TEXT COMMENT '图书简介',
    status TINYINT DEFAULT 1 COMMENT '状态：1正常，0下架',
    cover_url VARCHAR(255) COMMENT '封面地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_book_book_no (book_no)
) COMMENT='图书表';

CREATE TABLE borrow_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    record_no VARCHAR(50) NOT NULL COMMENT '借阅单号',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    borrow_time DATETIME COMMENT '借阅时间',
    return_time DATETIME COMMENT '归还时间',
    duration_days INT COMMENT '借阅天数',
    status VARCHAR(20) COMMENT '借阅状态：借阅中、已归还、逾期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_borrow_record_no (record_no),
    KEY idx_borrow_student_id (student_id),
    KEY idx_borrow_book_id (book_id),
    CONSTRAINT fk_borrow_student FOREIGN KEY (student_id) REFERENCES student (id),
    CONSTRAINT fk_borrow_book FOREIGN KEY (book_id) REFERENCES book (id)
) COMMENT='借阅记录表';

CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    student_id BIGINT NULL COMMENT '绑定的学生ID，仅学生账号使用',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    role VARCHAR(20) COMMENT '角色：admin/teacher/student',
    status TINYINT DEFAULT 1 COMMENT '状态：1正常，0禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_student_id (student_id),
    CONSTRAINT fk_user_student FOREIGN KEY (student_id) REFERENCES student (id)
) COMMENT='系统用户表';

CREATE TABLE student_profile (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    cluster_id INT NOT NULL COMMENT '聚类编号',
    profile_name VARCHAR(100) NOT NULL COMMENT '画像名称',
    profile_desc VARCHAR(255) COMMENT '画像描述',
    anomaly_score DECIMAL(10,4) DEFAULT 0 COMMENT '异常分数',
    is_anomaly TINYINT DEFAULT 0 COMMENT '是否异常：0否，1是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_student_profile_student_id (student_id),
    CONSTRAINT fk_profile_student FOREIGN KEY (student_id) REFERENCES student (id)
) COMMENT='学生画像表';

CREATE TABLE warning_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    profile_name VARCHAR(100) COMMENT '画像名称',
    profile_desc VARCHAR(255) COMMENT '画像描述',
    anomaly_score DECIMAL(10,4) DEFAULT 0 COMMENT '异常分数',
    is_anomaly TINYINT DEFAULT 0 COMMENT '是否异常：0否，1是',
    risk_level VARCHAR(20) NOT NULL COMMENT '风险等级：低风险/中风险/高风险',
    warning_score INT NOT NULL COMMENT '预警分数',
    warning_reason VARCHAR(500) COMMENT '预警原因',
    suggestion VARCHAR(500) COMMENT '建议措施',
    last_borrow_time DATETIME COMMENT '最近借阅时间',
    overdue_count INT DEFAULT 0 COMMENT '逾期次数',
    max_duration_days INT DEFAULT 0 COMMENT '最大借阅时长',
    main_category_ratio DECIMAL(5,2) DEFAULT 0 COMMENT '主类别集中度',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_warning_student_id (student_id),
    KEY idx_warning_risk_level (risk_level),
    CONSTRAINT fk_warning_student FOREIGN KEY (student_id) REFERENCES student (id)
) COMMENT='预警记录表';

CREATE TABLE recommendation_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    score INT NOT NULL COMMENT '推荐分数',
    rec_type VARCHAR(50) COMMENT '推荐类型',
    rec_reason VARCHAR(500) COMMENT '推荐理由',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_student_book (student_id, book_id),
    KEY idx_recommend_student_id (student_id),
    KEY idx_recommend_book_id (book_id),
    CONSTRAINT fk_recommend_student FOREIGN KEY (student_id) REFERENCES student (id),
    CONSTRAINT fk_recommend_book FOREIGN KEY (book_id) REFERENCES book (id)
) COMMENT='推荐记录表';

INSERT INTO student (id, student_no, name, gender, grade, class_name, status)
VALUES
    (101, '202300101', '张小明', '男', '2023级', '软件1班', 1),
    (102, '202300102', '李华', '女', '2023级', '软件1班', 1),
    (103, '202300103', '王芳', '女', '2023级', '软件2班', 1),
    (104, '202300104', '赵强', '男', '2023级', '软件2班', 1),
    (105, '202300105', '陈静', '女', '2023级', '软件3班', 1),
    (106, '202300106', '刘洋', '男', '2023级', '软件3班', 1),
    (107, '202400107', '孙悦', '女', '2024级', '软件1班', 1),
    (108, '202400108', '周凯', '男', '2024级', '软件2班', 1),
    (109, '202400109', '吴敏', '女', '2024级', '软件3班', 1),
    (110, '202400110', '郑宇', '男', '2024级', '软件3班', 1);

INSERT INTO sys_user (id, student_id, username, password, real_name, role, status)
VALUES
    (1, NULL, 'admin', HEX(RANDOM_BYTES(12)), '管理员', 'admin', 1),
    (2, NULL, 'teacher', HEX(RANDOM_BYTES(12)), '演示教师', 'teacher', 1),
    (3, 101, '202300101', HEX(RANDOM_BYTES(12)), '张小明', 'student', 1);

INSERT INTO book (id, book_no, book_name, category, author, publisher, keywords, description, status, cover_url)
VALUES
    (101, 'BK101', '活着', '文学', '余华', '作家出版社', '成长,人生,文学', '一本关于生命与命运的小说。', 1, NULL),
    (102, 'BK102', '小王子', '童话寓言', '圣埃克苏佩里', '人民文学出版社', '成长,童话,治愈', '适合青少年阅读的经典作品。', 1, NULL),
    (103, 'BK103', '时间简史', '科普', '霍金', '湖南科学技术出版社', '宇宙,科学,时间', '介绍宇宙与时间的科普图书。', 1, NULL),
    (104, 'BK104', '三体', '科幻小说', '刘慈欣', '重庆出版社', '宇宙,未来,文明', '中国科幻代表作品。', 1, NULL),
    (105, 'BK105', '西游记', '古典文学', '吴承恩', '人民文学出版社', '神话,冒险,古典', '中国古典四大名著之一。', 1, NULL),
    (106, 'BK106', '红楼梦', '古典文学', '曹雪芹', '人民文学出版社', '家族,人物,古典', '中国古典文学巅峰之作。', 1, NULL),
    (107, 'BK107', '全球通史', '历史', '斯塔夫里阿诺斯', '北京大学出版社', '世界,历史,文明', '世界历史通识读物。', 1, NULL),
    (108, 'BK108', '给青少年的心理成长书', '心理成长', '张文质', '教育科学出版社', '成长,心理,情绪', '帮助青少年认识自我。', 1, NULL),
    (109, 'BK109', '正念情绪管理', '心理成长', '李松蔚', '中信出版社', '情绪,自我管理,心理', '提升情绪管理能力。', 1, NULL),
    (110, 'BK110', '人工智能简史', '科普', '尼克', '机械工业出版社', 'AI,科技,未来', '人工智能发展入门读物。', 1, NULL);

INSERT INTO borrow_record (id, record_no, student_id, book_id, borrow_time, return_time, duration_days, status)
VALUES
    (1001, 'BR2026001', 101, 108, '2025-11-10 09:00:00', '2025-12-30 09:00:00', 50, '逾期'),
    (1002, 'BR2026002', 101, 109, '2026-01-05 10:00:00', '2026-02-25 10:00:00', 51, '逾期'),
    (1003, 'BR2026003', 101, 108, '2026-03-01 11:00:00', NULL, 40, '借阅中'),
    (1004, 'BR2026004', 101, 109, '2026-04-01 14:00:00', NULL, 20, '借阅中'),
    (1005, 'BR2026005', 102, 103, '2025-12-01 08:30:00', '2026-01-05 08:30:00', 35, '逾期'),
    (1006, 'BR2026006', 102, 110, '2026-02-10 09:20:00', '2026-02-25 09:20:00', 15, '已归还'),
    (1007, 'BR2026007', 102, 103, '2026-03-15 10:10:00', NULL, 18, '借阅中'),
    (1008, 'BR2026008', 103, 101, '2025-12-15 15:00:00', '2025-12-25 15:00:00', 10, '已归还'),
    (1009, 'BR2026009', 103, 102, '2026-01-12 14:30:00', '2026-01-22 14:30:00', 10, '已归还'),
    (1010, 'BR2026010', 103, 101, '2026-03-20 09:40:00', '2026-03-30 09:40:00', 10, '已归还'),
    (1011, 'BR2026011', 104, 107, '2025-11-01 10:00:00', '2025-11-10 10:00:00', 9, '已归还'),
    (1012, 'BR2026012', 105, 104, '2025-12-05 11:00:00', '2025-12-15 11:00:00', 10, '已归还'),
    (1013, 'BR2026013', 105, 103, '2026-01-10 16:00:00', '2026-01-18 16:00:00', 8, '已归还'),
    (1014, 'BR2026014', 105, 110, '2026-02-12 13:00:00', '2026-02-22 13:00:00', 10, '已归还'),
    (1015, 'BR2026015', 105, 104, '2026-03-08 15:20:00', NULL, 12, '借阅中'),
    (1016, 'BR2026016', 105, 103, '2026-04-10 09:00:00', NULL, 7, '借阅中'),
    (1017, 'BR2026017', 106, 105, '2025-12-20 08:00:00', '2025-12-30 08:00:00', 10, '已归还'),
    (1018, 'BR2026018', 106, 106, '2026-01-25 08:00:00', '2026-02-05 08:00:00', 11, '已归还'),
    (1019, 'BR2026019', 107, 102, '2026-01-03 10:00:00', '2026-01-13 10:00:00', 10, '已归还'),
    (1020, 'BR2026020', 107, 108, '2026-02-06 10:00:00', '2026-02-16 10:00:00', 10, '已归还'),
    (1021, 'BR2026021', 107, 109, '2026-03-09 10:00:00', NULL, 14, '借阅中'),
    (1022, 'BR2026022', 108, 107, '2026-01-15 09:00:00', '2026-02-20 09:00:00', 36, '逾期'),
    (1023, 'BR2026023', 108, 103, '2026-03-01 09:00:00', NULL, 18, '借阅中'),
    (1024, 'BR2026024', 109, 107, '2025-11-18 14:00:00', '2025-11-28 14:00:00', 10, '已归还'),
    (1025, 'BR2026025', 109, 107, '2026-01-18 14:00:00', '2026-01-28 14:00:00', 10, '已归还'),
    (1026, 'BR2026026', 109, 107, '2026-03-18 14:00:00', NULL, 12, '借阅中'),
    (1027, 'BR2026027', 110, 104, '2026-04-05 13:00:00', NULL, 10, '借阅中');

-- 保持演示数据相对于安装日期的新鲜度：原始样本以 2026-04-25 为分析基准日。
SET @seed_shift_days = DATEDIFF(CURDATE(), '2026-04-25');
UPDATE borrow_record
SET borrow_time = DATE_ADD(borrow_time, INTERVAL @seed_shift_days DAY),
    return_time = CASE
        WHEN return_time IS NULL THEN NULL
        ELSE DATE_ADD(return_time, INTERVAL @seed_shift_days DAY)
    END;

SELECT username, password AS initial_password FROM sys_user WHERE id IN (1, 2, 3) ORDER BY id;
