-- ============================================
-- 消息模块 - 数据库表创建
-- ============================================

-- 1. 消息主表
DROP TABLE IF EXISTS `fabaosi_message`;
CREATE TABLE `fabaosi_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `title` varchar(200) NOT NULL COMMENT '消息标题',
  `message_type` varchar(50) NOT NULL COMMENT '消息类型（数据字典：fabaosi_message_type）',
  `content` text COMMENT '消息内容（图文内容）',
  `send_target` varchar(50) NOT NULL COMMENT '发送目标：ALL-全部, ACTIVITY-活动人员, SELECTED-指定用户',
  `activity_id` bigint DEFAULT NULL COMMENT '关联活动ID（send_target=ACTIVITY时使用）',
  `activity_title` varchar(200) DEFAULT NULL COMMENT '关联活动名称（冗余）',
  `recipient_count` int DEFAULT 0 COMMENT '接收人数',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT '0' COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_message_type` (`message_type`),
  KEY `idx_send_target` (`send_target`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息主表';

-- 2. 消息-用户关联表（记录发送给谁、是否已读）
DROP TABLE IF EXISTS `fabaosi_message_user`;
CREATE TABLE `fabaosi_message_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `message_id` bigint NOT NULL COMMENT '消息ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `is_read` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否已读',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT '0' COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_message_id` (`message_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_user_read` (`user_id`, `is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息-用户关联表';

-- 3. 消息类型数据字典
INSERT IGNORE INTO `system_dict_type` (`name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('消息类型', 'fabaosi_message_type', 0, '消息模块 - 消息类型', '1', NOW(), '1', NOW(), b'0');

INSERT IGNORE INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `remark`, `color_type`, `css_class`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
(1, '公告', 'ANNOUNCEMENT', 'fabaosi_message_type', 0, '公告类型消息', 'primary', '', '1', NOW(), '1', NOW(), b'0'),
(2, '通知', 'NOTIFICATION', 'fabaosi_message_type', 0, '通知类型消息', 'success', '', '1', NOW(), '1', NOW(), b'0');
