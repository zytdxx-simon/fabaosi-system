-- ============================================================
-- 入住管理模块 - 建表脚本
-- 入住订单表 + 操作流水表
-- ============================================================

-- 1. 入住订单表
CREATE TABLE IF NOT EXISTS `fabaosi_checkin_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `order_no` varchar(32) NOT NULL COMMENT '订单号',
  `resident_name` varchar(100) NOT NULL COMMENT '入住人姓名',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `bed_id` bigint DEFAULT NULL COMMENT '床位ID',
  `bed_desc` varchar(500) DEFAULT NULL COMMENT '床位全路径描述（楼栋/单元/房号/床号/铺位）',
  `check_in_date` datetime DEFAULT NULL COMMENT '入住日期',
  `expected_check_out_date` datetime DEFAULT NULL COMMENT '预计退房日期',
  `actual_check_out_date` datetime DEFAULT NULL COMMENT '实际退房日期',
  `occupant_count` int NOT NULL DEFAULT 1 COMMENT '入住人数',
  `status` varchar(32) NOT NULL DEFAULT 'PENDING' COMMENT '订单状态：PENDING-待入住 CHECKED_IN-已入住 CHECKED_OUT-已退房 CANCELLED-已退订 VOIDED-已作废',
  `room_type_id` bigint DEFAULT NULL COMMENT '住房类型ID（冗余，方便筛选）',
  `building_id` bigint DEFAULT NULL COMMENT '楼栋ID（冗余，方便筛选）',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_status` (`status`),
  KEY `idx_check_in_date` (`check_in_date`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_bed_id` (`bed_id`),
  KEY `idx_resident_name` (`resident_name`),
  KEY `idx_room_type_id` (`room_type_id`),
  KEY `idx_building_id` (`building_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='住宿-入住订单';

-- 2. 操作流水表
CREATE TABLE IF NOT EXISTS `fabaosi_checkin_order_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `operation` varchar(32) NOT NULL COMMENT '操作类型：CREATE_RESERVATION-新增预定 DIRECT_CHECK_IN-直接入住 CONFIRM_CHECK_IN-确认入住 CANCEL-退订 CHECK_OUT-退房 MARK_CLEANED-标记已打扫 EDIT-编辑',
  `operator_name` varchar(100) DEFAULT NULL COMMENT '操作人姓名',
  `operate_time` datetime NOT NULL COMMENT '操作时间',
  `detail` varchar(500) DEFAULT NULL COMMENT '操作详情',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_operate_time` (`operate_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='住宿-入住订单操作流水';
