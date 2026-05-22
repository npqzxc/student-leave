-- ====================================
-- 学生请假管理系统 数据库初始化脚本
-- ====================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 学生表：tb_student
-- ----------------------------
DROP TABLE IF EXISTS `tb_student`;
CREATE TABLE `tb_student` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '学生ID',
  `student_no` varchar(50) NOT NULL COMMENT '学号',
  `name` varchar(50) NOT NULL COMMENT '姓名',
  `gender` char(1) DEFAULT '0' COMMENT '性别（0男 1女）',
  `class_name` varchar(100) DEFAULT NULL COMMENT '班级',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0正常 1删除）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_no` (`student_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生表';

-- ----------------------------
-- 教师表：tb_teacher
-- ----------------------------
DROP TABLE IF EXISTS `tb_teacher`;
CREATE TABLE `tb_teacher` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '教师ID',
  `teacher_no` varchar(50) NOT NULL COMMENT '工号',
  `name` varchar(50) NOT NULL COMMENT '姓名',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0正常 1删除）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_teacher_no` (`teacher_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教师表';

-- ----------------------------
-- 请假表：tb_leave
-- ----------------------------
DROP TABLE IF EXISTS `tb_leave`;
CREATE TABLE `tb_leave` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '请假ID',
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `student_name` varchar(50) NOT NULL COMMENT '学生姓名',
  `student_no` varchar(50) DEFAULT NULL COMMENT '学号',
  `class_name` varchar(100) DEFAULT NULL COMMENT '班级',
  `leave_type` varchar(20) NOT NULL COMMENT '请假类型（sick病假 personal事假 other其他）',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `reason` text NOT NULL COMMENT '请假原因',
  `status` char(1) DEFAULT '0' COMMENT '状态（0待审核 1已通过 2已驳回）',
  `audit_teacher_id` bigint DEFAULT NULL COMMENT '审核教师ID',
  `audit_teacher_name` varchar(50) DEFAULT NULL COMMENT '审核教师姓名',
  `audit_reason` text COMMENT '审核意见',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0正常 1删除）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='请假表';

-- ----------------------------
-- 初始化数据：学生账号
-- 密码：123456 (BCrypt加密)
-- ----------------------------
INSERT INTO `tb_student` (`student_no`, `name`, `gender`, `class_name`, `phone`, `password`, `email`) VALUES
('2024001', '张三', '0', '计算机2401班', '13800138001', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 'zhangsan@example.com'),
('2024002', '李四', '0', '计算机2401班', '13800138002', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 'lisi@example.com'),
('2024003', '王五', '1', '计算机2402班', '13800138003', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 'wangwu@example.com');

-- ----------------------------
-- 初始化数据：教师账号
-- 密码：123456 (BCrypt加密)
-- ----------------------------
INSERT INTO `tb_teacher` (`teacher_no`, `name`, `phone`, `password`, `email`) VALUES
('T001', '刘老师', '13900139001', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 'liuteacher@example.com'),
('T002', '陈老师', '13900139002', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 'chenteacher@example.com');

-- ----------------------------
-- 初始化数据：请假记录（演示数据）
-- ----------------------------
INSERT INTO `tb_leave` (`student_id`, `student_name`, `student_no`, `class_name`, `leave_type`, `start_time`, `end_time`, `reason`, `status`, `audit_teacher_id`, `audit_teacher_name`, `audit_reason`, `audit_time`) VALUES
(1, '张三', '2024001', '计算机2401班', 'sick', '2024-01-15 08:00:00', '2024-01-16 18:00:00', '感冒发烧，需要休息', '1', 1, '刘老师', '同意请假，注意休息', '2024-01-15 09:30:00'),
(1, '张三', '2024001', '计算机2401班', 'personal', '2024-01-20 08:00:00', '2024-01-20 18:00:00', '家中有事需要处理', '2', 1, '刘老师', '请假时间与重要考试冲突，建议调整时间', '2024-01-19 16:00:00'),
(2, '李四', '2024002', '计算机2401班', 'sick', '2024-01-18 08:00:00', '2024-01-19 18:00:00', '身体不适，需要去医院检查', '1', 1, '刘老师', '批准，祝早日康复', '2024-01-18 08:30:00'),
(3, '王五', '2024003', '计算机2402班', 'other', '2024-01-22 08:00:00', '2024-01-23 18:00:00', '参加校外比赛', '0', NULL, NULL, NULL, NULL);

SET FOREIGN_KEY_CHECKS = 1;
