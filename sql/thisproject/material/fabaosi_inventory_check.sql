-- ----------------------------
-- 盘点主表
-- ----------------------------
DROP TABLE IF EXISTS `fabaosi_material_inventory_check`;
CREATE TABLE `fabaosi_material_inventory_check` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
    `check_no` varchar(50) NOT NULL COMMENT '盘点单号（CK+日期+序号）',
    `warehouse_id` bigint DEFAULT NULL COMMENT '库房ID',
    `warehouse_name` varchar(200) DEFAULT NULL COMMENT '库房名称',
    `check_type` tinyint NOT NULL DEFAULT 1 COMMENT '盘点类型：1全盘 2抽盘',
    `status` tinyint NOT NULL DEFAULT 0 COMMENT '单据状态：0草稿 1已盘点 2审核完成 3作废',
    `check_user` varchar(64) DEFAULT NULL COMMENT '盘点人',
    `audit_user` varchar(64) DEFAULT NULL COMMENT '审核人',
    `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_check_no` (`check_no`),
    KEY `idx_warehouse_id` (`warehouse_id`),
    KEY `idx_status` (`status`),
    KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='盘点主表';

-- ----------------------------
-- 盘点明细表
-- ----------------------------
DROP TABLE IF EXISTS `fabaosi_inventory_check_item`;
CREATE TABLE `fabaosi_inventory_check_item` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
    `check_id` bigint NOT NULL COMMENT '盘点单ID',
    `material_id` bigint DEFAULT NULL COMMENT '物资ID（关联物资信息表）',
    `material_code` varchar(100) DEFAULT NULL COMMENT '物资编码',
    `material_name` varchar(200) NOT NULL COMMENT '物资名称',
    `specification` varchar(200) DEFAULT NULL COMMENT '规格型号',
    `unit` varchar(20) DEFAULT NULL COMMENT '单位',
    `category_id` bigint DEFAULT NULL COMMENT '所属分类ID',
    `category_name` varchar(200) DEFAULT NULL COMMENT '分类名称',
    `sys_qty` int NOT NULL DEFAULT 0 COMMENT '系统账面库存',
    `real_qty` int DEFAULT NULL COMMENT '实际盘点数量',
    `diff_qty` int DEFAULT NULL COMMENT '差异数量（实盘-账面）',
    `diff_reason` varchar(200) DEFAULT NULL COMMENT '差异原因（盘盈/漏登/损耗/丢失）',
    `remark` varchar(200) DEFAULT NULL COMMENT '行备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_check_id` (`check_id`),
    KEY `idx_material_name` (`material_name`),
    KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='盘点明细表';


-- ----------------------------
-- 物资入库表增加库存数量字段
-- ----------------------------
ALTER TABLE `fabaosi_material_inbound`
ADD COLUMN `stock_quantity` int NOT NULL DEFAULT 0 COMMENT '当前库存数量' AFTER `shelf_life`;
