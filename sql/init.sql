CREATE DATABASE IF NOT EXISTS reading_warning_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE reading_warning_system;

SET NAMES utf8mb4;

DROP TABLE IF EXISTS recommendation_record;
DROP TABLE IF EXISTS warning_record;
DROP TABLE IF EXISTS student_profile;
DROP TABLE IF EXISTS borrow_record;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS book;
DROP TABLE IF EXISTS student;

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

INSERT INTO sys_user (student_id, username, password, real_name, role, status)
VALUES
    (NULL, 'admin', HEX(RANDOM_BYTES(12)), '管理员', 'admin', 1),
    (NULL, 'teacher', HEX(RANDOM_BYTES(12)), '演示教师', 'teacher', 1);

SELECT username, password AS initial_password FROM sys_user ORDER BY id;
