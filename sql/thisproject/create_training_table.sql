-- 学修课程表
CREATE TABLE IF NOT EXISTS `fabaosi_training` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `title` varchar(100) NOT NULL COMMENT '标题',
  `subtitle` varchar(200) DEFAULT NULL COMMENT '副标题/介绍语',
  `description` text COMMENT '详细介绍/内容',
  `duration` varchar(50) DEFAULT NULL COMMENT '学修时长（如3个月）',
  `schedule` varchar(200) DEFAULT NULL COMMENT '学修周期/时间（如每周日 9:00-11:30）',
  `max_participants` int DEFAULT NULL COMMENT '人数限制',
  `current_participants` int DEFAULT 0 COMMENT '当前报名人数',
  `level` varchar(50) DEFAULT NULL COMMENT '级别（如入门级、进阶级）',
  `theme` varchar(20) DEFAULT 'green' COMMENT '主题色（green/yellow/blue/pink）',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序号（越小越靠前）',
  `form_id` bigint DEFAULT NULL COMMENT '关联报名表单ID',
  `open_registration` varchar(20) NOT NULL DEFAULT 'OPEN' COMMENT '是否开放报名（OPEN-开放 / CLOSED-关闭）',
  `status` varchar(20) NOT NULL DEFAULT 'ENABLE' COMMENT '状态（ENABLE/DISABLE）',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学修课程';
