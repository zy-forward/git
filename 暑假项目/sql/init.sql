-- =====================================================
-- 问卷调查系统数据库初始化脚本
-- 数据库: survey_db
-- 字符集: utf8mb4
-- =====================================================

CREATE DATABASE IF NOT EXISTS `survey_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE `survey_db`;

-- -----------------------------------------------------
-- 表: t_user 用户表
-- -----------------------------------------------------
DROP TABLE IF EXISTS `t_user`;
CREATE TABLE `t_user` (
  `user_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  `role` VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色: USER/ADMIN',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- -----------------------------------------------------
-- 表: t_survey 问卷表
-- -----------------------------------------------------
DROP TABLE IF EXISTS `t_survey`;
CREATE TABLE `t_survey` (
  `survey_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '问卷ID',
  `creator_id` BIGINT NOT NULL COMMENT '创建者ID',
  `title` VARCHAR(200) NOT NULL COMMENT '问卷标题',
  `description` TEXT COMMENT '问卷描述',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0草稿 1已发布 2已关闭',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deadline` DATETIME DEFAULT NULL COMMENT '截止时间',
  `is_anonymous` TINYINT NOT NULL DEFAULT 0 COMMENT '是否匿名: 0否 1是',
  `jump_logic` JSON COMMENT '跳转逻辑配置',
  PRIMARY KEY (`survey_id`),
  KEY `idx_creator_id` (`creator_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='问卷表';

-- -----------------------------------------------------
-- 表: t_question 题目表
-- -----------------------------------------------------
DROP TABLE IF EXISTS `t_question`;
CREATE TABLE `t_question` (
  `question_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '题目ID',
  `survey_id` BIGINT NOT NULL COMMENT '所属问卷ID',
  `question_type` TINYINT NOT NULL COMMENT '题目类型: 1单选 2多选 3填空 4评分',
  `content` TEXT NOT NULL COMMENT '题干内容',
  `options` JSON COMMENT '选项内容(JSON数组)',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序号',
  `is_required` TINYINT NOT NULL DEFAULT 1 COMMENT '是否必填: 0否 1是',
  `jump_rules` JSON COMMENT '逻辑跳题规则',
  PRIMARY KEY (`question_id`),
  KEY `idx_survey_id` (`survey_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目表';

-- -----------------------------------------------------
-- 表: t_answer 回答表
-- -----------------------------------------------------
DROP TABLE IF EXISTS `t_answer`;
CREATE TABLE `t_answer` (
  `answer_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '回答ID',
  `survey_id` BIGINT NOT NULL COMMENT '问卷ID',
  `user_id` BIGINT DEFAULT NULL COMMENT '填写用户ID(匿名时为null)',
  `fill_ip` VARCHAR(50) DEFAULT NULL COMMENT '填写IP地址',
  `submit_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  PRIMARY KEY (`answer_id`),
  KEY `idx_survey_id` (`survey_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='回答表';

-- -----------------------------------------------------
-- 表: t_answer_item 回答明细表
-- -----------------------------------------------------
DROP TABLE IF EXISTS `t_answer_item`;
CREATE TABLE `t_answer_item` (
  `item_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `answer_id` BIGINT NOT NULL COMMENT '回答ID',
  `question_id` BIGINT NOT NULL COMMENT '题目ID',
  `answer_content` TEXT COMMENT '回答内容',
  PRIMARY KEY (`item_id`),
  KEY `idx_answer_id` (`answer_id`),
  KEY `idx_question_id` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='回答明细表';


-- =====================================================
-- 测试数据
-- =====================================================

-- 管理员账号: admin / 123456 (密码使用MD5加密: e10adc3949ba59abbe56e057f20f883e)
INSERT INTO `t_user` (`username`, `password`, `role`, `nickname`) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', 'ADMIN', '系统管理员'),
('testuser', 'e10adc3949ba59abbe56e057f20f883e', 'USER', '测试用户');

-- 示例问卷
INSERT INTO `t_survey` (`creator_id`, `title`, `description`, `status`, `deadline`, `is_anonymous`, `jump_logic`) VALUES
(1, '2026年度员工满意度调查', '本问卷旨在了解员工对公司各方面工作的满意程度，您的反馈将帮助我们持续改进。', 1, '2026-12-31 23:59:59', 0, NULL),
(1, '产品使用体验调研', '感谢您使用我们的产品！请花费几分钟时间分享您宝贵的使用体验和建议。', 1, '2026-08-31 23:59:59', 1, NULL);

-- 示例题目 - 问卷1: 员工满意度调查（options字段为JSON字符串数组格式）
INSERT INTO `t_question` (`survey_id`, `question_type`, `content`, `options`, `sort_order`, `is_required`, `jump_rules`) VALUES
(1, 1, '您对目前的工作环境满意度如何？', '["非常满意","比较满意","一般","不太满意","很不满意"]', 1, 1, NULL),
(1, 2, '您认为公司最需要改进的方面有哪些？(可多选)', '["薪资福利","工作环境","晋升机制","培训发展","团队氛围"]', 2, 1, NULL),
(1, 3, '请简要描述您在工作中遇到的主要困难或建议：', NULL, 3, 1, NULL),
(1, 4, '请为公司整体管理打分(1-10分)：', '{"maxScore":10}', 4, 1, NULL);

-- 示例题目 - 问卷2: 产品使用体验调研
INSERT INTO `t_question` (`survey_id`, `question_type`, `content`, `options`, `sort_order`, `is_required`, `jump_rules`) VALUES
(2, 1, '您是通过什么渠道了解我们产品的？', '["朋友推荐","搜索引擎","社交媒体","广告推广","其他"]', 1, 1, NULL),
(2, 1, '您使用我们产品的频率是？', '["每天使用","每周几次","每月几次","偶尔使用"]', 2, 1, NULL),
(2, 3, '您最喜欢产品的哪个功能？为什么？', NULL, 3, 1, NULL),
(2, 2, '您希望产品增加哪些功能？(可多选)', '["数据分析报表","移动端适配","API接口开放","协作功能","自定义主题"]', 4, 0, NULL);
