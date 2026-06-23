-- 创建课程浏览记录表
CREATE TABLE IF NOT EXISTS `fabaosi_course_view_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID（未登录为NULL）',
  `user_name` varchar(100) DEFAULT NULL COMMENT '用户姓名',
  `user_mobile` varchar(20) DEFAULT NULL COMMENT '用户手机号',
  `ip_address` varchar(50) DEFAULT NULL COMMENT 'IP地址',
  `enter_time` datetime NOT NULL COMMENT '进入时间',
  `leave_time` datetime DEFAULT NULL COMMENT '离开时间',
  `view_seconds` int NOT NULL DEFAULT 0 COMMENT '停留时长（秒）',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_course_id` (`course_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_enter_time` (`enter_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程浏览记录';
