USE reading_warning_system;

SET NAMES utf8mb4;

SET @db_name = DATABASE();

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1
            FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = @db_name
              AND TABLE_NAME = 'sys_user'
              AND COLUMN_NAME = 'student_id'
        ),
        'SELECT 1',
        'ALTER TABLE sys_user ADD COLUMN student_id BIGINT NULL COMMENT ''绑定的学生ID，仅学生账号使用'' AFTER id'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1
            FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA = @db_name
              AND TABLE_NAME = 'sys_user'
              AND INDEX_NAME = 'idx_user_student_id'
        ),
        'SELECT 1',
        'ALTER TABLE sys_user ADD KEY idx_user_student_id (student_id)'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1
            FROM information_schema.TABLE_CONSTRAINTS
            WHERE CONSTRAINT_SCHEMA = @db_name
              AND TABLE_NAME = 'sys_user'
              AND CONSTRAINT_NAME = 'fk_user_student'
        ),
        'SELECT 1',
        'ALTER TABLE sys_user ADD CONSTRAINT fk_user_student FOREIGN KEY (student_id) REFERENCES student (id)'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @demo_teacher_password = HEX(RANDOM_BYTES(12));
SET @demo_student_password = HEX(RANDOM_BYTES(12));

INSERT INTO sys_user (student_id, username, password, real_name, role, status)
SELECT NULL, 'teacher', @demo_teacher_password, '演示教师', 'teacher', 1
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username = 'teacher');
SET @created_demo_teacher = ROW_COUNT();

INSERT INTO sys_user (student_id, username, password, real_name, role, status)
SELECT s.id, s.student_no, @demo_student_password, s.name, 'student', 1
FROM student s
WHERE s.id = 101
  AND NOT EXISTS (SELECT 1 FROM sys_user u WHERE u.username = s.student_no);
SET @created_demo_student = ROW_COUNT();

SELECT 'teacher' AS username, @demo_teacher_password AS initial_password WHERE @created_demo_teacher = 1
UNION ALL
SELECT student_no, @demo_student_password FROM student WHERE id = 101 AND @created_demo_student = 1;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1
            FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = @db_name
              AND TABLE_NAME = 'book'
              AND COLUMN_NAME = 'cover_url'
        ),
        'SELECT 1',
        'ALTER TABLE book ADD COLUMN cover_url VARCHAR(255) NULL COMMENT ''封面地址'' AFTER status'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1
            FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = @db_name
              AND TABLE_NAME = 'borrow_record'
              AND COLUMN_NAME = 'record_no'
        ),
        'SELECT 1',
        'ALTER TABLE borrow_record ADD COLUMN record_no VARCHAR(50) NULL COMMENT ''借阅单号'' FIRST'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE borrow_record
SET record_no = CONCAT('BR', DATE_FORMAT(COALESCE(create_time, NOW()), '%Y%m%d'), LPAD(id, 6, '0'))
WHERE record_no IS NULL OR record_no = '';

ALTER TABLE borrow_record
MODIFY COLUMN record_no VARCHAR(50) NOT NULL COMMENT '借阅单号';

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1
            FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA = @db_name
              AND TABLE_NAME = 'borrow_record'
              AND INDEX_NAME = 'uk_borrow_record_no'
        ),
        'SELECT 1',
        'ALTER TABLE borrow_record ADD UNIQUE KEY uk_borrow_record_no (record_no)'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1
            FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = @db_name
              AND TABLE_NAME = 'warning_record'
              AND COLUMN_NAME = 'profile_name'
        ),
        'SELECT 1',
        'ALTER TABLE warning_record ADD COLUMN profile_name VARCHAR(100) NULL COMMENT ''画像名称'' AFTER student_id'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1
            FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = @db_name
              AND TABLE_NAME = 'warning_record'
              AND COLUMN_NAME = 'profile_desc'
        ),
        'SELECT 1',
        'ALTER TABLE warning_record ADD COLUMN profile_desc VARCHAR(255) NULL COMMENT ''画像描述'' AFTER profile_name'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1
            FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = @db_name
              AND TABLE_NAME = 'warning_record'
              AND COLUMN_NAME = 'anomaly_score'
        ),
        'SELECT 1',
        'ALTER TABLE warning_record ADD COLUMN anomaly_score DECIMAL(10,4) DEFAULT 0 COMMENT ''异常分数'' AFTER profile_desc'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1
            FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = @db_name
              AND TABLE_NAME = 'warning_record'
              AND COLUMN_NAME = 'is_anomaly'
        ),
        'SELECT 1',
        'ALTER TABLE warning_record ADD COLUMN is_anomaly TINYINT DEFAULT 0 COMMENT ''是否异常：0否，1是'' AFTER anomaly_score'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1
            FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = @db_name
              AND TABLE_NAME = 'recommendation_record'
              AND COLUMN_NAME = 'rec_type'
        ),
        'SELECT 1',
        'ALTER TABLE recommendation_record ADD COLUMN rec_type VARCHAR(50) NULL COMMENT ''推荐类型'' AFTER score'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1
            FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = @db_name
              AND TABLE_NAME = 'student'
              AND COLUMN_NAME = 'student_no'
        ),
        'SELECT 1',
        'ALTER TABLE student ADD COLUMN student_no VARCHAR(50) NULL COMMENT ''学号'' AFTER id'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1
            FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA = @db_name
              AND TABLE_NAME = 'student'
              AND INDEX_NAME = 'uk_student_student_no'
        ),
        'SELECT 1',
        'ALTER TABLE student ADD UNIQUE KEY uk_student_student_no (student_no)'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1
            FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA = @db_name
              AND TABLE_NAME = 'book'
              AND INDEX_NAME = 'uk_book_book_no'
        ),
        'SELECT 1',
        'ALTER TABLE book ADD UNIQUE KEY uk_book_book_no (book_no)'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
