-- ============================================================
-- 房间业务管理模块 - 每日快照相关表
-- ============================================================

-- 1. 房间每日快照表（记录每天每个房间的状态）
CREATE TABLE IF NOT EXISTS `fabaosi_room_daily_snapshot` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `snapshot_date` date NOT NULL COMMENT '快照日期',
  `room_id` bigint NOT NULL COMMENT '房间ID',
  `room_status` varchar(20) NOT NULL COMMENT '房间状态：OCCUPIED/DIRTY/VACANT/RESERVED',
  `total_beds` int NOT NULL DEFAULT 0 COMMENT '总床位数',
  `occupied_beds` int NOT NULL DEFAULT 0 COMMENT '在住床位数',
  `dirty_beds` int NOT NULL DEFAULT 0 COMMENT '脏床位数',
  `vacant_beds` int NOT NULL DEFAULT 0 COMMENT '空闲床位数',
  `reserved_beds` int NOT NULL DEFAULT 0 COMMENT '已预定床位数',
  `resident_count` int NOT NULL DEFAULT 0 COMMENT '房间内总人数',
  `creator` varchar(64) DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_date_room` (`snapshot_date`, `room_id`, `deleted`),
  KEY `idx_snapshot_date` (`snapshot_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='住宿-房间每日快照';

-- 2. 每日汇总统计表（聚合数据，方便日历快速加载）
CREATE TABLE IF NOT EXISTS `fabaosi_daily_stats_summary` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `stats_date` date NOT NULL COMMENT '统计日期',
  `total_rooms` int NOT NULL DEFAULT 0 COMMENT '总房间数',
  `occupied_rooms` int NOT NULL DEFAULT 0 COMMENT '在住房间数',
  `dirty_rooms` int NOT NULL DEFAULT 0 COMMENT '脏房数',
  `vacant_rooms` int NOT NULL DEFAULT 0 COMMENT '空房数',
  `reserved_rooms` int NOT NULL DEFAULT 0 COMMENT '已预定房数',
  `total_people` int NOT NULL DEFAULT 0 COMMENT '总人数',
  `male_monk_count` int NOT NULL DEFAULT 0 COMMENT '出家师父男众',
  `female_monk_count` int NOT NULL DEFAULT 0 COMMENT '出家师父女众',
  `male_laity_count` int NOT NULL DEFAULT 0 COMMENT '在家男众',
  `female_laity_count` int NOT NULL DEFAULT 0 COMMENT '在家女众',
  `creator` varchar(64) DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stats_date` (`stats_date`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='住宿-每日统计汇总';
