-- =============================================
-- 固定资产模块 - 数据库建表脚本
-- =============================================

-- ----------------------------
-- 固定资产部门表（树形结构）
-- ----------------------------
DROP TABLE IF EXISTS `fabaosi_fixed_asset_dept`;
CREATE TABLE `fabaosi_fixed_asset_dept` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '部门编号',
    `parent_id` bigint NOT NULL DEFAULT 0 COMMENT '父部门ID（0=根节点）',
    `name` varchar(100) NOT NULL COMMENT '部门名称',
    `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='固定资产部门表';

-- ----------------------------
-- 固定资产表
-- ----------------------------
DROP TABLE IF EXISTS `fabaosi_fixed_asset`;
CREATE TABLE `fabaosi_fixed_asset` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '资产编号（序号）',
    `dept_id` bigint NOT NULL COMMENT '所属部门ID',
    `asset_code` varchar(100) DEFAULT NULL COMMENT '资产编号',
    `asset_name` varchar(200) NOT NULL COMMENT '资产名称',
    `specification` varchar(200) DEFAULT NULL COMMENT '规格/型号',
    `unit_price` decimal(10,2) DEFAULT NULL COMMENT '单价（元）',
    `quantity` int NOT NULL DEFAULT 1 COMMENT '数量',
    `purchase_date` date DEFAULT NULL COMMENT '购入日期',
    `location` varchar(200) DEFAULT NULL COMMENT '使用/保管地点',
    `user_name` varchar(100) DEFAULT NULL COMMENT '使用人/保管人',
    `handover_date` date DEFAULT NULL COMMENT '交接日期',
    `supervisor` varchar(100) DEFAULT NULL COMMENT '监管人',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_dept_id` (`dept_id`),
    KEY `idx_asset_name` (`asset_name`),
    KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='固定资产表';

-- ----------------------------
-- 固定资产变更记录表
-- ----------------------------
DROP TABLE IF EXISTS `fabaosi_fixed_asset_change`;
CREATE TABLE `fabaosi_fixed_asset_change` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录编号',
    `asset_id` bigint NOT NULL COMMENT '资产ID',
    `change_type` varchar(50) DEFAULT NULL COMMENT '变更类型(INBOUND=入库,OUTBOUND=出库,CHECK=盘点,CORRECT=更正,OTHER=其他)',
    `modifier_id` bigint DEFAULT NULL COMMENT '修改人ID',
    `modifier_name` varchar(64) DEFAULT NULL COMMENT '修改人姓名',
    `modify_time` datetime NOT NULL COMMENT '修改时间',
    `before_data` varchar(2000) DEFAULT NULL COMMENT '变更前数据(JSON)',
    `after_data` varchar(2000) DEFAULT NULL COMMENT '变更后数据(JSON)',
    `remark` varchar(500) DEFAULT NULL COMMENT '变更原因',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_asset_id` (`asset_id`),
    KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='固定资产变更记录表';
