-- ----------------------------
-- 物资入库表
-- ----------------------------
DROP TABLE IF EXISTS `fabaosi_material_inbound`;
CREATE TABLE `fabaosi_material_inbound` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '入库编号',
    `material_name` varchar(200) NOT NULL COMMENT '物资名称',
    `specification` varchar(200) DEFAULT NULL COMMENT '规格型号',
    `unit` varchar(20) NOT NULL COMMENT '单位（箱/桶/瓶/斤/件）',
    `purchase_price` decimal(10,2) DEFAULT NULL COMMENT '采购单价（元）',
    `suggested_price` decimal(10,2) DEFAULT NULL COMMENT '建议售价（元）',
    `warning_stock` int NOT NULL DEFAULT 0 COMMENT '警戒库存',
    `category_id` bigint DEFAULT NULL COMMENT '所属分类ID',
    `is_for_sale` tinyint NOT NULL DEFAULT 0 COMMENT '是否售卖（0否 1是）',
    `storage_room` varchar(200) DEFAULT NULL COMMENT '存放库房',
    `shelf_life` int DEFAULT NULL COMMENT '保质期（天）',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_material_name` (`material_name`),
    KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物资入库表';
