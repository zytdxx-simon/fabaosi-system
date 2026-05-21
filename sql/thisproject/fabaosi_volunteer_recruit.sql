-- ----------------------------
-- 志工招募表
-- ----------------------------
DROP TABLE IF EXISTS `fabaosi_volunteer_recruit`;
CREATE TABLE `fabaosi_volunteer_recruit` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `title` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标题',
  `author` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '作者',
  `publish_time` date NOT NULL COMMENT '发布时间',
  `department` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '部门',
  `content` text COLLATE utf8mb4_unicode_ci COMMENT '正文内容(富文本)',
  `form_id` bigint DEFAULT NULL COMMENT '关联表单编号',
  `volunteer_type` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '招募类型',
  `creator` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT '0' COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_title` (`title`),
  KEY `idx_volunteer_type` (`volunteer_type`),
  KEY `idx_publish_time` (`publish_time`),
  KEY `idx_department` (`department`),
  KEY `idx_form_id` (`form_id`),
  KEY `idx_author` (`author`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='志工招募';
