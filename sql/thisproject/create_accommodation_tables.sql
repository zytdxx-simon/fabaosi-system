-- ============================================================
-- 住宿管理模块 - 建表脚本
-- 层级：住房类型 → 楼栋 → 单元 → 房间 → 床位
-- ============================================================

-- 1. 住房类型
CREATE TABLE IF NOT EXISTS `fabaosi_room_type` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `name` varchar(100) NOT NULL COMMENT '住房类型名称',
  `gender` tinyint NOT NULL DEFAULT 2 COMMENT '性别限制：0-男 1-女 2-不限',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='住宿-住房类型';

-- 2. 楼栋
CREATE TABLE IF NOT EXISTS `fabaosi_building` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `room_type_id` bigint NOT NULL COMMENT '住房类型ID',
  `name` varchar(100) NOT NULL COMMENT '楼栋名称',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_room_type_id` (`room_type_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='住宿-楼栋';

-- 3. 单元
CREATE TABLE IF NOT EXISTS `fabaosi_unit` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `building_id` bigint NOT NULL COMMENT '楼栋ID',
  `name` varchar(100) NOT NULL COMMENT '单元名称',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_building_id` (`building_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='住宿-单元';

-- 4. 房间
CREATE TABLE IF NOT EXISTS `fabaosi_room` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `unit_id` bigint NOT NULL COMMENT '单元ID',
  `room_no` varchar(50) NOT NULL COMMENT '房号',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_unit_id` (`unit_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='住宿-房间';

-- 5. 床位
CREATE TABLE IF NOT EXISTS `fabaosi_bed` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `room_id` bigint NOT NULL COMMENT '房间ID',
  `bed_no` varchar(50) NOT NULL COMMENT '床号',
  `position` varchar(20) DEFAULT 'default' COMMENT '位置：default-默认 upper-上铺 lower-下铺 middle-中铺',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-空闲 1-占用 2-停用',
  `current_resident_id` bigint DEFAULT NULL COMMENT '当前住户ID',
  `current_check_in_time` datetime DEFAULT NULL COMMENT '当前入住时间',
  `expected_check_out_time` datetime DEFAULT NULL COMMENT '预计离开时间',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_room_id` (`room_id`),
  KEY `idx_current_resident_id` (`current_resident_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='住宿-床位';

-- 6. 住宿人员档案
CREATE TABLE IF NOT EXISTS `fabaosi_resident` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `name` varchar(100) NOT NULL COMMENT '姓名',
  `gender` tinyint DEFAULT NULL COMMENT '性别：0-男 1-女',
  `age` int DEFAULT NULL COMMENT '年龄',
  `id_card` varchar(50) DEFAULT NULL COMMENT '身份证号',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `category` varchar(50) DEFAULT NULL COMMENT '分类（字典：fabaosi_resident_category）',
  `source_type` tinyint NOT NULL DEFAULT 0 COMMENT '来源：0-手动建档 1-活动报名',
  `source_submission_id` bigint DEFAULT NULL COMMENT '来源报名ID',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_name` (`name`),
  KEY `idx_id_card` (`id_card`),
  KEY `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='住宿-住宿人员档案';

-- 7. 床位占用记录
CREATE TABLE IF NOT EXISTS `fabaosi_bed_occupancy` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `bed_id` bigint NOT NULL COMMENT '床位ID',
  `resident_id` bigint NOT NULL COMMENT '住宿人员ID',
  `check_in_time` datetime NOT NULL COMMENT '入住时间',
  `check_out_time` datetime DEFAULT NULL COMMENT '离开时间',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-在住 1-已退',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_bed_id` (`bed_id`),
  KEY `idx_resident_id` (`resident_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='住宿-床位占用记录';
