-- ============================================================
-- IntelliEdu 智能教育管理平台 · 数据库初始化脚本
-- 维护人：E（数据库与特色功能）
-- 数据库：MySQL 8.0+，字符集 utf8mb4
-- 使用方法：
--   mysql -u root -p < database/intelliedu.sql
-- 说明：脚本可重复执行，会先删除旧表再重建；演示数据均为虚构信息。
-- ============================================================

CREATE DATABASE IF NOT EXISTS intelliedu
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE intelliedu;

-- 按外键依赖顺序删除，保证脚本可重复执行
DROP TABLE IF EXISTS score;
DROP TABLE IF EXISTS enrollment;
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS teacher;
DROP TABLE IF EXISTS student;
DROP TABLE IF EXISTS sys_user;

-- ------------------------------------------------------------
-- 1. 学生表：学号唯一
-- ------------------------------------------------------------
CREATE TABLE student (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    student_no  VARCHAR(20)     NOT NULL COMMENT '学号，唯一',
    name        VARCHAR(50)     NOT NULL COMMENT '姓名',
    gender      VARCHAR(4)      NOT NULL DEFAULT '男' COMMENT '性别：男/女',
    major       VARCHAR(64)     NOT NULL COMMENT '专业',
    class_name  VARCHAR(64)     NOT NULL COMMENT '班级',
    phone       VARCHAR(20)     DEFAULT NULL COMMENT '联系电话',
    email       VARCHAR(100)    DEFAULT NULL COMMENT '邮箱',
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_no (student_no),
    KEY idx_student_major (major)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '学生信息表';

-- ------------------------------------------------------------
-- 2. 教师表：教师编号唯一，一位教师可教授多门课程
-- ------------------------------------------------------------
CREATE TABLE teacher (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    teacher_no  VARCHAR(20)     NOT NULL COMMENT '教师编号，唯一',
    name        VARCHAR(50)     NOT NULL COMMENT '姓名',
    title       VARCHAR(20)     NOT NULL DEFAULT '讲师' COMMENT '职称',
    department  VARCHAR(64)     NOT NULL COMMENT '所属院系',
    phone       VARCHAR(20)     DEFAULT NULL COMMENT '联系电话',
    email       VARCHAR(100)    DEFAULT NULL COMMENT '邮箱',
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_teacher_no (teacher_no)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '教师信息表';

-- ------------------------------------------------------------
-- 3. 课程表：课程编号唯一，通过 teacher_id 关联教师
-- ------------------------------------------------------------
CREATE TABLE course (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    course_no   VARCHAR(20)     NOT NULL COMMENT '课程编号，唯一',
    name        VARCHAR(80)     NOT NULL COMMENT '课程名称',
    credit      DECIMAL(3, 1)   NOT NULL COMMENT '学分',
    hours       INT             NOT NULL COMMENT '学时',
    teacher_id  BIGINT UNSIGNED NOT NULL COMMENT '授课教师',
    semester    VARCHAR(20)     NOT NULL COMMENT '开课学期，例如 2026-2027-1',
    capacity    INT             NOT NULL DEFAULT 50 COMMENT '容量',
    description VARCHAR(255)    DEFAULT NULL COMMENT '课程简介',
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_no (course_no),
    KEY idx_course_teacher (teacher_id),
    CONSTRAINT fk_course_teacher FOREIGN KEY (teacher_id) REFERENCES teacher (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '课程信息表';

-- ------------------------------------------------------------
-- 4. 选课表：同一学生不能重复选择同一门课程
-- ------------------------------------------------------------
CREATE TABLE enrollment (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    student_id  BIGINT UNSIGNED NOT NULL COMMENT '学生',
    course_id   BIGINT UNSIGNED NOT NULL COMMENT '课程',
    semester    VARCHAR(20)     NOT NULL COMMENT '选课学期',
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_course (student_id, course_id),
    KEY idx_enrollment_course (course_id),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES student (id),
    CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id) REFERENCES course (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '选课记录表';

-- ------------------------------------------------------------
-- 5. 成绩表：一条选课记录只保存一份最终成绩，范围 0-100
-- ------------------------------------------------------------
CREATE TABLE score (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    enrollment_id BIGINT UNSIGNED NOT NULL COMMENT '选课记录，唯一',
    score         DECIMAL(5, 1)   NOT NULL COMMENT '最终成绩，0-100',
    recorded_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '录入时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_score_enrollment (enrollment_id),
    CONSTRAINT fk_score_enrollment FOREIGN KEY (enrollment_id) REFERENCES enrollment (id),
    CONSTRAINT ck_score_range CHECK (score >= 0 AND score <= 100)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '成绩表';

-- ------------------------------------------------------------
-- 6. 系统用户表：用户名唯一，保存密码哈希与角色
--    密码哈希算法：SHA-256(salt + 明文)，salt 为 16 位十六进制随机串
-- ------------------------------------------------------------
CREATE TABLE sys_user (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    username      VARCHAR(50)     NOT NULL COMMENT '登录名，唯一',
    password_hash CHAR(64)        NOT NULL COMMENT 'SHA-256(salt + 密码)',
    salt          CHAR(16)        NOT NULL COMMENT '密码盐',
    role          VARCHAR(20)     NOT NULL COMMENT '角色：ADMIN/TEACHER/STUDENT',
    display_name  VARCHAR(50)     NOT NULL COMMENT '显示名称',
    student_id    BIGINT UNSIGNED DEFAULT NULL COMMENT '学生账号关联的学生',
    created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_sys_user_student (student_id),
    CONSTRAINT fk_sys_user_student FOREIGN KEY (student_id) REFERENCES student (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '系统用户表';

-- ============================================================
-- 演示数据（全部为虚构信息）
-- ============================================================

INSERT INTO student (student_no, name, gender, major, class_name, phone, email) VALUES
('20230001', '林晓', '女', '计算机科学与技术', '计科2301', '13800000001', 'linxiao@example.edu'),
('20230002', '陈志远', '男', '计算机科学与技术', '计科2301', '13800000002', 'chenzhiyuan@example.edu'),
('20230003', '王雨桐', '女', '软件工程', '软工2301', '13800000003', 'wangyutong@example.edu'),
('20230004', '赵一鸣', '男', '软件工程', '软工2302', '13800000004', 'zhaoyiming@example.edu'),
('20230005', '周静怡', '女', '数据科学与大数据技术', '数据2301', '13800000005', 'zhoujingyi@example.edu'),
('20230006', '孙浩然', '男', '数据科学与大数据技术', '数据2301', '13800000006', 'sunhaoran@example.edu'),
('20230007', '李思彤', '女', '信息安全', '信安2301', '13800000007', 'lisitong@example.edu'),
('20230008', '吴子豪', '男', '信息安全', '信安2301', '13800000008', 'wuzihao@example.edu'),
('20230009', '郑可欣', '女', '计算机科学与技术', '计科2302', '13800000009', 'zhengkexin@example.edu'),
('20230010', '黄俊杰', '男', '软件工程', '软工2301', '13800000010', 'huangjunjie@example.edu'),
('20230011', '许安然', '女', '数据科学与大数据技术', '数据2302', '13800000011', 'xuanran@example.edu'),
('20230012', '马天宇', '男', '计算机科学与技术', '计科2302', '13800000012', 'matianyu@example.edu');

INSERT INTO teacher (teacher_no, name, title, department, phone, email) VALUES
('T1001', '王强', '教授', '计算机学院', '13900000001', 'wangqiang@example.edu'),
('T1002', '李敏', '副教授', '计算机学院', '13900000002', 'limin@example.edu'),
('T1003', '张浩', '讲师', '计算机学院', '13900000003', 'zhanghao@example.edu'),
('T1004', '陈静', '副教授', '软件学院', '13900000004', 'chenjing@example.edu'),
('T1005', '刘洋', '讲师', '数据科学学院', '13900000005', 'liuyang@example.edu'),
('T1006', '赵蕾', '教授', '网络空间安全学院', '13900000006', 'zhaolei@example.edu');

INSERT INTO course (course_no, name, credit, hours, teacher_id, semester, capacity, description) VALUES
('CS101', '程序设计基础', 4.0, 64, 1, '2026-2027-1', 60, '以 Java 为载体的程序设计入门课程'),
('CS201', '数据结构', 4.0, 64, 1, '2026-2027-1', 55, '线性表、树、图与常用算法'),
('CS202', '数据库原理', 3.0, 48, 2, '2026-2027-1', 50, '关系模型、SQL 与事务'),
('CS203', '计算机网络', 3.0, 48, 3, '2026-2027-1', 50, 'TCP/IP 协议栈与网络编程'),
('SE201', '软件工程', 3.0, 48, 4, '2026-2027-1', 45, '需求分析、设计与项目管理'),
('DS301', '机器学习导论', 3.0, 48, 5, '2026-2027-1', 40, '监督学习基础与模型评估'),
('IS301', '网络安全技术', 3.0, 48, 6, '2026-2027-1', 40, '密码学应用与攻防基础'),
('MA101', '高等数学（上）', 5.0, 80, 5, '2026-2027-1', 100, '极限、导数与积分');

INSERT INTO enrollment (student_id, course_id, semester) VALUES
(1, 1, '2026-2027-1'),
(1, 2, '2026-2027-1'),
(1, 3, '2026-2027-1'),
(2, 1, '2026-2027-1'),
(2, 2, '2026-2027-1'),
(2, 4, '2026-2027-1'),
(3, 1, '2026-2027-1'),
(3, 5, '2026-2027-1'),
(4, 2, '2026-2027-1'),
(4, 5, '2026-2027-1'),
(5, 1, '2026-2027-1'),
(5, 6, '2026-2027-1'),
(6, 3, '2026-2027-1'),
(6, 6, '2026-2027-1'),
(7, 4, '2026-2027-1'),
(7, 7, '2026-2027-1'),
(8, 4, '2026-2027-1'),
(8, 7, '2026-2027-1'),
(9, 1, '2026-2027-1'),
(9, 3, '2026-2027-1'),
(10, 2, '2026-2027-1'),
(10, 5, '2026-2027-1'),
(11, 6, '2026-2027-1'),
(11, 8, '2026-2027-1'),
(12, 1, '2026-2027-1'),
(12, 4, '2026-2027-1');

INSERT INTO score (enrollment_id, score) VALUES
(1, 92.0),
(2, 85.5),
(3, 78.0),
(4, 88.0),
(5, 74.0),
(6, 63.0),
(7, 95.0),
(8, 81.5),
(9, 69.0),
(10, 72.0),
(11, 58.0),
(12, 90.5),
(13, 76.0),
(14, 84.0),
(15, 61.0),
(16, 88.5),
(17, 79.0),
(18, 55.0),
(19, 97.0),
(20, 83.0);

-- 演示账号：admin/admin123（管理员）、teacher01/teacher123（教师）、20230001/student123（学生）
INSERT INTO sys_user (username, password_hash, salt, role, display_name, student_id) VALUES
('admin', '9879a6c081970a685052bdaf0cba84347009c2f6f758c7a05257f5dcd6485ca8', 'a1b2c3d4e5f60718', 'ADMIN', '系统管理员', NULL),
('teacher01', 'ecd89f143141f0ba87a0f22985456a083f0f6f28dddfd1ce2e77287e01a04906', '0f1e2d3c4b5a6978', 'TEACHER', '王强', NULL),
('20230001', '5146e2bf814bd014940a363f0badf4203d2c99ad00e5d073a16d7612125dc946', '9182736455aabbcc', 'STUDENT', '林晓', 1);

-- 数据核对：学生 12、教师 6、课程 8、选课 26、成绩 20、账号 3
SELECT
    (SELECT COUNT(*) FROM student)    AS student_count,
    (SELECT COUNT(*) FROM teacher)    AS teacher_count,
    (SELECT COUNT(*) FROM course)     AS course_count,
    (SELECT COUNT(*) FROM enrollment) AS enrollment_count,
    (SELECT COUNT(*) FROM score)      AS score_count,
    (SELECT COUNT(*) FROM sys_user)   AS user_count;
