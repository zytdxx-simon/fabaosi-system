-- 课程管理表
CREATE TABLE IF NOT EXISTS `fabaosi_course` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `title` varchar(200) NOT NULL COMMENT '标题',
  `author` varchar(100) DEFAULT NULL COMMENT '作者',
  `training_id` bigint DEFAULT NULL COMMENT '所属学修班ID',
  `course_type` varchar(20) NOT NULL COMMENT '课程类型（LECTURE/讲义, AUDIO/音频, VIDEO/视频, ARTICLE/文章）',
  `publish_time` datetime DEFAULT NULL COMMENT '发布时间',
  `cover_image` varchar(500) DEFAULT NULL COMMENT '封面图片URL',
  `content` longtext COMMENT '图文内容（富文本）',
  `click_count` int NOT NULL DEFAULT 0 COMMENT '点击数',
  `status` varchar(20) NOT NULL DEFAULT 'ENABLE' COMMENT '状态（ENABLE/DISABLE）',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程管理';

-- 课程学习记录表
CREATE TABLE IF NOT EXISTS `fabaosi_course_study_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `user_id` bigint NOT NULL COMMENT '学习人ID',
  `study_time` datetime NOT NULL COMMENT '学习时间',
  `study_notes` text COMMENT '学习心得',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_course_id` (`course_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程学习记录';

-- 课程类型数据字典
INSERT INTO `system_dict_type` (`name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('课程类型', 'fabaosi_course_type', 0, '课程类型（讲义/音频/视频/文章）', 'admin', NOW(), 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE `name` = '课程类型', `remark` = '课程类型（讲义/音频/视频/文章）', `updater` = 'admin', `update_time` = NOW();

INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
(1, '讲义', 'LECTURE', 'fabaosi_course_type', 0, 'default', '', '讲义类型课程', 'admin', NOW(), 'admin', NOW(), 0),
(2, '音频', 'AUDIO', 'fabaosi_course_type', 0, 'default', '', '音频类型课程', 'admin', NOW(), 'admin', NOW(), 0),
(3, '视频', 'VIDEO', 'fabaosi_course_type', 0, 'default', '', '视频类型课程', 'admin', NOW(), 'admin', NOW(), 0),
(4, '文章', 'ARTICLE', 'fabaosi_course_type', 0, 'default', '', '文章类型课程', 'admin', NOW(), 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE `label` = VALUES(`label`), `updater` = 'admin', `update_time` = NOW();
