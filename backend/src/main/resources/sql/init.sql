-- 高校毕业论文管理系统数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS thesis_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE thesis_management;

-- ============================================
-- 1. 角色表
-- ============================================
DROP TABLE IF EXISTS role_menu;
DROP TABLE IF EXISTS defense_record;
DROP TABLE IF EXISTS defense_group;
DROP TABLE IF EXISTS plagiarism_check;
DROP TABLE IF EXISTS document;
DROP TABLE IF EXISTS topic_application;
DROP TABLE IF EXISTS topic;
DROP TABLE IF EXISTS topic_type;
DROP TABLE IF EXISTS notice;
DROP TABLE IF EXISTS user;
DROP TABLE IF EXISTS major;
DROP TABLE IF EXISTS college;
DROP TABLE IF EXISTS menu;
DROP TABLE IF EXISTS role;

CREATE TABLE role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_key VARCHAR(50) NOT NULL COMMENT '角色标识',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT = '角色表';

-- ============================================
-- 2. 菜单表
-- ============================================
CREATE TABLE menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜单ID',
    menu_name VARCHAR(100) NOT NULL COMMENT '菜单名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    path VARCHAR(200) COMMENT '路由路径',
    component VARCHAR(200) COMMENT '组件路径',
    icon VARCHAR(100) COMMENT '图标',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    status INT DEFAULT 1 COMMENT '状态：0隐藏 1显示',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT = '菜单表';

-- ============================================
-- 3. 角色菜单关联表
-- ============================================
CREATE TABLE role_menu (
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (role_id, menu_id)
) COMMENT = '角色菜单关联表';

-- ============================================
-- 4. 学院表
-- ============================================
CREATE TABLE college (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '学院ID',
    college_name VARCHAR(100) NOT NULL COMMENT '学院名称',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT = '学院表';

-- ============================================
-- 5. 专业表
-- ============================================
CREATE TABLE major (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '专业ID',
    major_name VARCHAR(100) NOT NULL COMMENT '专业名称',
    college_id BIGINT COMMENT '所属学院ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT = '专业表';

-- ============================================
-- 6. 用户表
-- ============================================
CREATE TABLE user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码（SHA-256加密）',
    real_name VARCHAR(50) COMMENT '真实姓名',
    avatar VARCHAR(500) COMMENT '头像路径',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    role_id BIGINT COMMENT '角色ID',
    college_id BIGINT COMMENT '学院ID',
    major_id BIGINT COMMENT '专业ID',
    class_name VARCHAR(50) COMMENT '班级',
    student_no VARCHAR(50) COMMENT '学号',
    teacher_no VARCHAR(50) COMMENT '工号',
    title VARCHAR(50) COMMENT '职称',
    direction VARCHAR(200) COMMENT '研究方向',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT = '用户表';

-- ============================================
-- 7. 课题类型表
-- ============================================
CREATE TABLE topic_type (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '类型ID',
    type_name VARCHAR(100) NOT NULL COMMENT '类型名称',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT = '课题类型表';

-- ============================================
-- 8. 课题表
-- ============================================
CREATE TABLE topic (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '课题ID',
    title VARCHAR(200) NOT NULL COMMENT '课题标题',
    topic_type_id BIGINT COMMENT '课题类型ID',
    teacher_id BIGINT COMMENT '发布教师ID',
    description TEXT COMMENT '课题描述',
    requirements TEXT COMMENT '课题要求',
    max_students INT DEFAULT 1 COMMENT '最大学生数',
    current_students INT DEFAULT 0 COMMENT '当前已选学生数',
    status INT DEFAULT 0 COMMENT '状态：0待审核 1已通过 2已驳回',
    audit_opinion VARCHAR(500) COMMENT '审核意见',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT = '课题表';

-- ============================================
-- 9. 选题申报表
-- ============================================
CREATE TABLE topic_application (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '申报ID',
    topic_id BIGINT NOT NULL COMMENT '课题ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    status INT DEFAULT 0 COMMENT '状态：0待审核 1已通过 2已驳回',
    reject_reason VARCHAR(500) COMMENT '驳回原因',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT = '选题申报表';

-- ============================================
-- 10. 论文文档表
-- ============================================
CREATE TABLE document (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '文档ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    doc_type VARCHAR(50) COMMENT '文档类型',
    file_name VARCHAR(500) COMMENT '文件原始名称',
    file_path VARCHAR(500) COMMENT '文件存储路径',
    file_size BIGINT COMMENT '文件大小（字节）',
    stage VARCHAR(50) COMMENT '提交阶段',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT = '论文文档表';

-- ============================================
-- 11. 查重记录表
-- ============================================
CREATE TABLE plagiarism_check (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    document_id BIGINT COMMENT '文档ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    status INT DEFAULT 0 COMMENT '状态：0待检测 1检测中 2已完成',
    similarity_rate DOUBLE COMMENT '相似率（百分比）',
    report_path VARCHAR(500) COMMENT '查重报告路径',
    suggestion VARCHAR(1000) COMMENT '修改建议',
    check_time DATETIME COMMENT '检测时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT = '查重记录表';

-- ============================================
-- 12. 答辩分组表
-- ============================================
CREATE TABLE defense_group (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分组ID',
    group_name VARCHAR(100) NOT NULL COMMENT '分组名称',
    defense_date DATETIME COMMENT '答辩日期',
    defense_location VARCHAR(200) COMMENT '答辩地点',
    teacher_ids VARCHAR(500) COMMENT '评审教师ID列表',
    description TEXT COMMENT '描述/要求',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT = '答辩分组表';

-- ============================================
-- 13. 答辩记录表
-- ============================================
CREATE TABLE defense_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    defense_group_id BIGINT COMMENT '答辩分组ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    score DOUBLE COMMENT '答辩成绩',
    comment TEXT COMMENT '评语',
    status INT DEFAULT 0 COMMENT '状态：0待答辩 1已完成',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT = '答辩记录表';

-- ============================================
-- 14. 公告表
-- ============================================
CREATE TABLE notice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '公告ID',
    title VARCHAR(200) NOT NULL COMMENT '公告标题',
    content TEXT COMMENT '公告内容',
    publisher_id BIGINT COMMENT '发布者ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT = '公告表';

-- ==============================================================
-- 初始数据
-- ==============================================================

-- 角色数据
INSERT INTO role (id, role_name, role_key, status, create_time) VALUES
(1, '管理员', 'admin', 1, '2025-09-01 08:30:00'),
(2, '教师', 'teacher', 1, '2025-09-01 08:30:00'),
(3, '学生', 'student', 1, '2025-09-01 08:30:00');

-- 菜单数据（id编排：管理员菜单1xx，教师菜单2xx，学生菜单3xx）
INSERT INTO menu (id, menu_name, parent_id, path, component, icon, sort_order, status, create_time) VALUES
-- 管理员顶级菜单
(1, '首页', 0, '/home', 'Home', 'House', 1, 1, '2025-09-01 09:00:00'),
(2, '用户管理', 0, '/user', '', 'User', 2, 1, '2025-09-01 09:00:00'),
(3, '学生管理', 2, '/user/student', 'user/Student', 'Avatar', 1, 1, '2025-09-01 09:00:00'),
(4, '教师管理', 2, '/user/teacher', 'user/Teacher', 'Postcard', 2, 1, '2025-09-01 09:00:00'),
(5, '权限管理', 0, '/auth', '', 'Lock', 3, 1, '2025-09-01 09:00:00'),
(6, '角色管理', 5, '/auth/role', 'auth/Role', 'Stamp', 1, 1, '2025-09-01 09:00:00'),
(7, '菜单管理', 5, '/auth/menu', 'auth/Menu', 'Menu', 2, 1, '2025-09-01 09:00:00'),
(9, '基础数据', 0, '/basedata', '', 'Files', 4, 1, '2025-09-01 09:00:00'),
(10, '学院管理', 9, '/basedata/college', 'basedata/College', 'School', 1, 1, '2025-09-01 09:00:00'),
(11, '专业管理', 9, '/basedata/major', 'basedata/Major', 'Reading', 2, 1, '2025-09-01 09:00:00'),
(12, '课题类型', 9, '/basedata/topicType', 'basedata/TopicType', 'Collection', 3, 1, '2025-09-01 09:00:00'),
(13, '课题管理', 0, '/topic', '', 'Document', 5, 1, '2025-09-01 09:00:00'),
(14, '课题审核', 13, '/topic/audit', 'topic/TopicAudit', 'Select', 1, 1, '2025-09-01 09:00:00'),
(15, '选题管理', 13, '/topic/application', 'topic/ApplicationList', 'List', 2, 1, '2025-09-01 09:00:00'),
(16, '查重管理', 0, '/plagiarism', 'plagiarism/List', 'Search', 6, 1, '2025-09-01 09:00:00'),
(17, '答辩管理', 0, '/defense', '', 'Trophy', 7, 1, '2025-09-01 09:00:00'),
(18, '答辩分组', 17, '/defense/group', 'defense/Group', 'Grid', 1, 1, '2025-09-01 09:00:00'),
(19, '答辩记录', 17, '/defense/record', 'defense/Record', 'Notebook', 2, 1, '2025-09-01 09:00:00'),
(20, '公告管理', 0, '/notice', 'notice/List', 'Bell', 8, 1, '2025-09-01 09:00:00'),
-- 教师菜单
(101, '首页', 0, '/home', 'Home', 'House', 1, 1, '2025-09-01 09:00:00'),
(102, '课题管理', 0, '/topic', '', 'Document', 2, 1, '2025-09-01 09:00:00'),
(103, '我的课题', 102, '/topic/my', 'topic/MyTopic', 'Tickets', 1, 1, '2025-09-01 09:00:00'),
(104, '选题审核', 102, '/topic/review', 'topic/TeacherReview', 'Select', 2, 1, '2025-09-01 09:00:00'),
(105, '学生指导', 0, '/guide', '', 'UserFilled', 3, 1, '2025-09-01 09:00:00'),
(106, '指导学生', 105, '/guide/students', 'guide/Students', 'Avatar', 1, 1, '2025-09-01 09:00:00'),
(107, '文档管理', 105, '/guide/document', 'guide/Document', 'Folder', 2, 1, '2025-09-01 09:00:00'),
(108, '查重管理', 0, '/plagiarism', 'plagiarism/TeacherList', 'Search', 4, 1, '2025-09-01 09:00:00'),
(109, '答辩评审', 0, '/defense/review', 'defense/TeacherReview', 'Trophy', 5, 1, '2025-09-01 09:00:00'),
(110, '公告查看', 0, '/notice', 'notice/View', 'Bell', 6, 1, '2025-09-01 09:00:00'),
-- 学生菜单
(201, '首页', 0, '/home', 'Home', 'House', 1, 1, '2025-09-01 09:00:00'),
(202, '选题中心', 0, '/topic', '', 'Document', 2, 1, '2025-09-01 09:00:00'),
(203, '课题列表', 202, '/topic/list', 'topic/AvailableTopics', 'List', 1, 1, '2025-09-01 09:00:00'),
(204, '我的申报', 202, '/topic/myApply', 'topic/MyApplication', 'Tickets', 2, 1, '2025-09-01 09:00:00'),
(205, '论文管理', 0, '/thesis', '', 'FolderOpened', 3, 1, '2025-09-01 09:00:00'),
(206, '文档提交', 205, '/thesis/upload', 'thesis/Upload', 'Upload', 1, 1, '2025-09-01 09:00:00'),
(207, '查重申请', 205, '/thesis/plagiarism', 'thesis/PlagiarismApply', 'Search', 2, 1, '2025-09-01 09:00:00'),
(208, '答辩信息', 0, '/defense/my', 'defense/MyDefense', 'Trophy', 4, 1, '2025-09-01 09:00:00'),
(209, '公告查看', 0, '/notice', 'notice/View', 'Bell', 5, 1, '2025-09-01 09:00:00');

-- 管理员角色-菜单关联
INSERT INTO role_menu (role_id, menu_id) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,9),(1,10),
(1,11),(1,12),(1,13),(1,14),(1,15),(1,16),(1,17),(1,18),(1,19),(1,20);

-- 教师角色-菜单关联
INSERT INTO role_menu (role_id, menu_id) VALUES
(2,101),(2,102),(2,103),(2,104),(2,105),(2,106),(2,107),(2,108),(2,109),(2,110);

-- 学生角色-菜单关联
INSERT INTO role_menu (role_id, menu_id) VALUES
(3,201),(3,202),(3,203),(3,204),(3,205),(3,206),(3,207),(3,208),(3,209);

-- 学院数据
INSERT INTO college (id, college_name, create_time) VALUES
(1, '计算机与信息工程学院', '2025-09-02 10:00:00'),
(2, '机械与电子工程学院', '2025-09-02 10:05:00'),
(3, '经济与管理学院', '2025-09-03 09:30:00'),
(4, '文学与教育学院', '2025-09-03 14:00:00'),
(5, '理学院', '2025-09-04 08:30:00'),
(6, '艺术设计学院', '2025-09-05 11:00:00');

-- 专业数据
INSERT INTO major (id, major_name, college_id, create_time) VALUES
(1, '计算机科学与技术', 1, '2025-09-02 10:30:00'),
(2, '软件工程', 1, '2025-09-02 10:35:00'),
(3, '信息安全', 1, '2025-09-02 11:00:00'),
(4, '数据科学与大数据', 1, '2025-09-03 09:00:00'),
(5, '机械设计制造及自动化', 2, '2025-09-03 10:00:00'),
(6, '电子信息工程', 2, '2025-09-03 10:30:00'),
(7, '工商管理', 3, '2025-09-04 09:00:00'),
(8, '会计学', 3, '2025-09-04 09:30:00'),
(9, '汉语言文学', 4, '2025-09-04 14:30:00'),
(10, '英语', 4, '2025-09-04 15:00:00'),
(11, '数学与应用数学', 5, '2025-09-05 09:00:00'),
(12, '视觉传达设计', 6, '2025-09-05 11:30:00');

-- 用户数据（密码123456，SHA-256: 8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92）
INSERT INTO user (id, username, password, real_name, phone, email, role_id, college_id, major_id, class_name, student_no, teacher_no, title, direction, status, create_time) VALUES
-- 管理员
(1, 'admin', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '系统管理员', '13800000001', 'admin@college.edu.cn', 1, 1, NULL, NULL, NULL, NULL, NULL, NULL, 1, '2025-09-01 08:00:00'),
-- 教师
(2, 'teacher1', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '张建国', '13900001001', 'zhangjg@college.edu.cn', 2, 1, 1, NULL, NULL, 'T2024001', '教授', '人工智能与机器学习', 1, '2025-09-05 09:00:00'),
(3, 'teacher2', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '李明华', '13900001002', 'limh@college.edu.cn', 2, 1, 2, NULL, NULL, 'T2024002', '副教授', '软件架构与微服务', 1, '2025-09-06 10:00:00'),
(4, 'teacher3', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '王秀芳', '13900001003', 'wangxf@college.edu.cn', 2, 1, 3, NULL, NULL, 'T2024003', '讲师', '网络安全与密码学', 1, '2025-09-07 14:00:00'),
(5, 'teacher4', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '刘建平', '13900001004', 'liujp@college.edu.cn', 2, 2, 5, NULL, NULL, 'T2024004', '教授', '智能制造与控制', 1, '2025-09-08 09:30:00'),
(6, 'teacher5', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '陈晓婷', '13900001005', 'chenxt@college.edu.cn', 2, 3, 7, NULL, NULL, 'T2024005', '副教授', '电子商务与信息系统', 1, '2025-09-10 11:00:00'),
-- 学生
(7, 'student1', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '王诺心', '15800001001', 'wangnx@stu.edu.cn', 3, 1, 1, '计算机科学与技术1班', '52206051038', NULL, NULL, NULL, 1, '2025-09-12 08:30:00'),
(8, 'student2', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '赵志远', '15800001002', 'zhaozy@stu.edu.cn', 3, 1, 1, '计算机科学与技术1班', '52206051039', NULL, NULL, NULL, 1, '2025-09-12 09:00:00'),
(9, 'student3', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '孙丽萍', '15800001003', 'sunlp@stu.edu.cn', 3, 1, 2, '软件工程1班', '52206051040', NULL, NULL, NULL, 1, '2025-09-13 10:00:00'),
(10, 'student4', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '周文博', '15800001004', 'zhouwb@stu.edu.cn', 3, 1, 2, '软件工程1班', '52206051041', NULL, NULL, NULL, 1, '2025-09-14 08:00:00'),
(11, 'student5', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '钱雅琪', '15800001005', 'qianyq@stu.edu.cn', 3, 1, 3, '信息安全1班', '52206051042', NULL, NULL, NULL, 1, '2025-09-15 09:30:00'),
(12, 'student6', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '吴凯瑞', '15800001006', 'wukr@stu.edu.cn', 3, 2, 5, '机械设计1班', '52206051043', NULL, NULL, NULL, 1, '2025-09-16 14:00:00'),
(13, 'student7', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '郑思涵', '15800001007', 'zhengsh@stu.edu.cn', 3, 2, 6, '电子信息1班', '52206051044', NULL, NULL, NULL, 1, '2025-09-17 10:00:00'),
(14, 'student8', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '冯子轩', '15800001008', 'fengzx@stu.edu.cn', 3, 3, 7, '工商管理1班', '52206051045', NULL, NULL, NULL, 1, '2025-09-18 08:30:00'),
(15, 'student9', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '陈嘉怡', '15800001009', 'chenjy@stu.edu.cn', 3, 3, 8, '会计学1班', '52206051046', NULL, NULL, NULL, 1, '2025-09-19 09:00:00'),
(16, 'student10', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '林浩然', '15800001010', 'linhr@stu.edu.cn', 3, 1, 4, '大数据1班', '52206051047', NULL, NULL, NULL, 1, '2025-09-20 11:00:00');

-- 课题类型数据
INSERT INTO topic_type (id, type_name, create_time) VALUES
(1, '理论研究', '2025-09-10 09:00:00'),
(2, '应用开发', '2025-09-10 09:05:00'),
(3, '实验研究', '2025-09-10 09:10:00'),
(4, '调研报告', '2025-09-10 09:15:00'),
(5, '综合设计', '2025-09-10 09:20:00');

-- 课题数据
INSERT INTO topic (id, title, topic_type_id, teacher_id, description, requirements, max_students, current_students, status, audit_opinion, create_time) VALUES
(1, '基于SpringBoot的高校毕业论文管理系统设计与实现', 2, 2, '开发一套基于SpringBoot+Vue3的高校毕业论文全流程管理系统，实现选题、查重、答辩管理等功能', '要求熟悉Java、SpringBoot、Vue3、MySQL等技术栈', 2, 1, 1, '同意', '2025-10-05 09:00:00'),
(2, '基于机器学习的文本情感分析系统研究', 1, 2, '利用机器学习算法对中文文本进行情感分类，构建情感分析模型', '要求有Python基础，了解机器学习基本算法', 2, 1, 1, '同意', '2025-10-06 10:30:00'),
(3, '基于微服务架构的在线教育平台设计', 2, 3, '采用SpringCloud微服务架构设计在线教育平台，包括课程管理、直播、考试等模块', '要求熟悉SpringCloud、Docker、Redis等技术', 1, 1, 1, '同意', '2025-10-08 14:00:00'),
(4, '网络安全态势感知系统研究', 1, 4, '研究网络安全态势感知技术，设计并实现网络流量监测与威胁检测系统', '要求了解网络安全基础知识，熟悉Python或Java', 2, 1, 1, '同意', '2025-10-10 09:30:00'),
(5, '工业机器人运动控制算法优化研究', 3, 5, '研究工业机器人的运动控制算法，优化路径规划和轨迹跟踪性能', '要求有自动控制理论基础，熟悉MATLAB或C++', 1, 1, 1, '同意', '2025-10-12 11:00:00'),
(6, '中小企业电子商务发展策略研究', 4, 6, '调查分析中小企业电子商务发展现状，提出发展策略建议', '要求有良好的调研能力和数据分析能力', 2, 1, 1, '同意', '2025-10-15 08:30:00'),
(7, '基于深度学习的图像识别系统开发', 2, 2, '利用深度学习技术实现图像分类和目标检测功能', '要求了解CNN、YOLO等深度学习模型', 2, 0, 1, '同意', '2025-10-18 10:00:00'),
(8, '云原生技术在高校信息化中的应用研究', 1, 3, '研究云原生技术（容器化、Kubernetes等）在高校信息化建设中的应用方案', '要求了解Docker、Kubernetes基础知识', 1, 0, 1, '同意', '2025-10-20 14:30:00'),
(9, '物联网智能家居系统设计与实现', 5, 5, '设计并实现基于物联网技术的智能家居控制系统', '要求了解嵌入式系统和网络通信协议', 2, 0, 0, NULL, '2025-10-25 09:00:00'),
(10, '大数据分析在市场营销中的应用', 4, 6, '研究大数据分析技术在市场营销领域的应用方式和效果', '要求有数据分析基础，了解大数据工具', 2, 0, 0, NULL, '2025-10-28 15:00:00');

-- 选题申报数据
INSERT INTO topic_application (id, topic_id, student_id, status, reject_reason, create_time, update_time) VALUES
(1, 1, 7, 1, NULL, '2025-11-01 08:30:00', '2025-11-02 10:00:00'),
(2, 2, 8, 1, NULL, '2025-11-01 09:00:00', '2025-11-02 10:30:00'),
(3, 3, 9, 1, NULL, '2025-11-02 10:00:00', '2025-11-03 09:00:00'),
(4, 4, 11, 1, NULL, '2025-11-03 14:00:00', '2025-11-04 08:30:00'),
(5, 5, 12, 1, NULL, '2025-11-05 09:30:00', '2025-11-06 10:00:00'),
(6, 6, 14, 1, NULL, '2025-11-06 11:00:00', '2025-11-07 09:00:00'),
(7, 1, 10, 0, NULL, '2025-11-08 08:00:00', '2025-11-08 08:00:00'),
(8, 2, 16, 2, '名额已满，请选择其他课题', '2025-11-10 09:00:00', '2025-11-11 10:00:00'),
(9, 7, 13, 0, NULL, '2025-11-12 10:00:00', '2025-11-12 10:00:00'),
(10, 6, 15, 1, NULL, '2025-11-13 14:00:00', '2025-11-14 09:00:00');

-- 论文文档数据
INSERT INTO document (id, student_id, doc_type, file_name, file_path, file_size, stage, create_time) VALUES
(1, 7, '开题报告', '王诺心_开题报告.docx', 'documents/doc1.docx', 1048576, '开题报告', '2025-11-15 09:00:00'),
(2, 8, '开题报告', '赵志远_开题报告.docx', 'documents/doc2.docx', 923456, '开题报告', '2025-11-16 10:30:00'),
(3, 9, '开题报告', '孙丽萍_开题报告.docx', 'documents/doc3.docx', 876543, '开题报告', '2025-11-18 14:00:00'),
(4, 7, '中期报告', '王诺心_中期检查报告.docx', 'documents/doc4.docx', 1234567, '中期报告', '2025-12-10 08:30:00'),
(5, 8, '中期报告', '赵志远_中期检查报告.docx', 'documents/doc5.docx', 1123456, '中期报告', '2025-12-12 09:00:00'),
(6, 7, '毕业论文', '王诺心_毕业论文终稿.docx', 'documents/doc6.docx', 3456789, '毕业论文', '2026-02-20 10:00:00'),
(7, 11, '开题报告', '钱雅琪_开题报告.docx', 'documents/doc7.docx', 956432, '开题报告', '2025-11-20 09:30:00'),
(8, 12, '开题报告', '吴凯瑞_开题报告.docx', 'documents/doc8.docx', 1087654, '开题报告', '2025-11-22 14:00:00'),
(9, 14, '开题报告', '冯子轩_开题报告.docx', 'documents/doc9.docx', 897654, '开题报告', '2025-11-25 08:00:00'),
(10, 9, '毕业论文', '孙丽萍_毕业论文初稿.docx', 'documents/doc10.docx', 2987654, '毕业论文', '2026-01-15 10:00:00'),
(11, 8, '毕业论文', '赵志远_毕业论文终稿.docx', 'documents/doc11.docx', 3654321, '毕业论文', '2026-03-01 09:30:00'),
(12, 15, '开题报告', '陈嘉怡_开题报告.docx', 'documents/doc12.docx', 934567, '开题报告', '2025-11-28 11:00:00');

-- 查重记录数据
INSERT INTO plagiarism_check (id, document_id, student_id, status, similarity_rate, report_path, check_time, create_time) VALUES
(1, 6, 7, 2, 12.5, NULL, '2026-02-22 14:00:00', '2026-02-21 09:00:00'),
(2, 11, 8, 2, 8.3, NULL, '2026-03-03 10:00:00', '2026-03-02 08:30:00'),
(3, 10, 9, 2, 22.7, NULL, '2026-01-18 16:00:00', '2026-01-16 10:00:00'),
(4, 10, 9, 1, NULL, NULL, NULL, '2026-02-10 09:00:00'),
(5, 1, 11, 0, NULL, NULL, NULL, '2026-01-20 14:00:00'),
(6, 8, 12, 2, 15.2, NULL, '2025-12-28 11:00:00', '2025-12-26 09:30:00');

-- 答辩分组数据
INSERT INTO defense_group (id, group_name, defense_date, defense_location, teacher_ids, description, create_time) VALUES
(1, '第一答辩组', '2026-05-20 08:30:00', '教学楼A301', '2,3', '主要负责计算机科学与技术专业学生答辩', '2026-03-15 09:00:00'),
(2, '第二答辩组', '2026-05-20 14:00:00', '教学楼A302', '3,4', '主要负责软件工程和信息安全专业学生答辩', '2026-03-15 09:30:00'),
(3, '第三答辩组', '2026-05-21 08:30:00', '教学楼B201', '5,6', '主要负责其他学院学生答辩', '2026-03-16 10:00:00');

-- 答辩记录数据
INSERT INTO defense_record (id, defense_group_id, student_id, score, comment, status, create_time) VALUES
(1, 1, 7, 92, '选题新颖，系统功能完整，答辩表现优秀', 1, '2026-04-01 09:00:00'),
(2, 1, 8, 85, '论文结构完整，但部分内容需要完善', 1, '2026-04-01 09:30:00'),
(3, 2, 9, 78, '系统实现基本达标，论文写作需加强', 1, '2026-04-01 10:00:00'),
(4, 2, 11, 88, '研究方法得当，实验数据充实', 1, '2026-04-01 14:00:00'),
(5, 3, 12, 75, '设计方案合理，但创新性不足', 1, '2026-04-02 09:00:00'),
(6, 3, 14, 82, '调研分析深入，建议部分可进一步完善', 1, '2026-04-02 09:30:00'),
(7, 1, 10, NULL, NULL, 0, '2026-04-05 08:00:00'),
(8, 3, 15, 90, '论文结构清晰，数据分析到位', 1, '2026-04-02 14:00:00');

-- 公告数据
INSERT INTO notice (id, title, content, publisher_id, create_time) VALUES
(1, '2026届毕业论文工作启动通知', '各位同学及指导教师：\n2026届毕业论文（设计）工作现已正式启动。请各位同学于2025年11月15日前通过系统完成选题申报，指导教师请于2025年11月20日前完成选题审核。\n\n详细时间安排如下：\n1. 选题申报阶段：2025年10月-11月\n2. 开题报告阶段：2025年11月-12月\n3. 中期检查阶段：2025年12月-2026年1月\n4. 论文撰写阶段：2026年1月-4月\n5. 查重与答辩阶段：2026年4月-5月\n\n请各位严格按照时间节点完成各阶段任务。', 1, '2025-10-01 09:00:00'),
(2, '关于毕业论文查重说明', '各位同学：\n毕业论文查重工作即将开始。请注意以下事项：\n1. 查重系统开放时间：2026年3月1日-4月30日\n2. 每位同学有2次免费查重机会\n3. 论文重复率要求低于30%\n4. 查重通过后方可参加答辩\n\n请同学们认真修改论文，确保原创性。', 1, '2026-02-25 10:00:00'),
(3, '答辩安排通知', '各位师生：\n2026届毕业论文答辩安排如下：\n答辩日期：2026年5月20日-5月21日\n答辩地点：教学楼A栋、B栋\n\n具体分组信息请在系统中查看。请各位学生准备好答辩PPT和相关材料。', 1, '2026-04-01 08:00:00'),
(4, '毕业论文格式规范要求', '各位同学：\n请注意毕业论文格式规范要求：\n1. 论文正文使用宋体四号字，1.5倍行距\n2. 标题使用黑体，各级标题字号依次递减\n3. 参考文献不少于15篇，其中英文文献不少于3篇\n4. 论文字数不少于8000字\n\n详细格式模板请从学院网站下载。', 1, '2025-10-15 14:00:00'),
(5, '中期检查通知', '各位师生：\n毕业论文中期检查工作即将开展。\n时间：2025年12月20日-2026年1月10日\n请各位学生按时提交中期检查报告，指导教师及时完成审阅工作。', 1, '2025-12-15 09:00:00');
