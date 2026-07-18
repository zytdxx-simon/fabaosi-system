-- ----------------------------
-- 库房资产表
-- ----------------------------
DROP TABLE IF EXISTS `fabaosi_warehouse_asset`;
CREATE TABLE `fabaosi_warehouse_asset` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '资产编号（序号）',
    `warehouse_id` bigint NOT NULL COMMENT '所属库房ID',
    `category_id` bigint DEFAULT NULL COMMENT '资产类别ID',
    `category_name` varchar(100) DEFAULT NULL COMMENT '资产类别名称',
    `material_code` varchar(100) DEFAULT NULL COMMENT '资产编号',
    `material_name` varchar(200) NOT NULL COMMENT '资产名称',
    `specification` varchar(200) DEFAULT NULL COMMENT '规格/型号',
    `unit_price` decimal(10,2) DEFAULT NULL COMMENT '单价（元）',
    `quantity` int NOT NULL DEFAULT 1 COMMENT '数量',
    `purchase_date` date DEFAULT NULL COMMENT '购入日期',
    `user_name` varchar(100) DEFAULT NULL COMMENT '使用人',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_warehouse_id` (`warehouse_id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_material_name` (`material_name`),
    KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库房资产表';

-- ----------------------------
-- 库房资产变更记录表
-- ----------------------------
DROP TABLE IF EXISTS `fabaosi_warehouse_asset_change`;
CREATE TABLE `fabaosi_warehouse_asset_change` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录编号',
    `asset_id` bigint NOT NULL COMMENT '资产ID',
    `modifier_id` bigint DEFAULT NULL COMMENT '修改人ID',
    `modifier_name` varchar(64) DEFAULT NULL COMMENT '修改人姓名',
    `modify_time` datetime NOT NULL COMMENT '修改时间',
    `change_type` varchar(50) DEFAULT NULL COMMENT '变更类型(INBOUND=入库,OUTBOUND=出库,CHECK=盘点,CORRECT=更正,OTHER=其他)',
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库房资产变更记录表';

-- ----------------------------
-- 物资分类表新增 warehouse_id 字段
-- ----------------------------
ALTER TABLE `fabaosi_material_category` ADD COLUMN `warehouse_id` bigint DEFAULT NULL COMMENT '所属库房ID（NULL=全局分类）' AFTER `status`;
ALTER TABLE `fabaosi_material_category` ADD KEY `idx_warehouse_id` (`warehouse_id`);

-- ----------------------------
-- 库房资产变更记录表新增 change_type 字段
-- ----------------------------
ALTER TABLE `fabaosi_warehouse_asset_change` ADD COLUMN `change_type` varchar(50) DEFAULT NULL COMMENT '变更类型(INBOUND=入库,OUTBOUND=出库,CHECK=盘点,CORRECT=更正,OTHER=其他)' AFTER `asset_id`;
