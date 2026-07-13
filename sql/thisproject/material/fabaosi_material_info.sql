-- ----------------------------
-- 物资信息表（用于物资名称自动补全和编码管理）
-- 说明：从物资入库数据同步，用于物资名称、编码的快速检索
-- 创建时间：2026-06-19
-- ----------------------------
DROP TABLE IF EXISTS `fabaosi_material_info`;
CREATE TABLE `fabaosi_material_info` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '物资编号',
    `material_code` varchar(100) NOT NULL COMMENT '物资编码',
    `material_name` varchar(200) NOT NULL COMMENT '物资名称',
    `category_id` bigint DEFAULT NULL COMMENT '所属分类ID',
    `category_name` varchar(200) DEFAULT NULL COMMENT '分类名称',
    `unit` varchar(20) DEFAULT NULL COMMENT '单位',
    `specification` varchar(200) DEFAULT NULL COMMENT '规格型号',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_material_code` (`material_code`),
    KEY `idx_material_name` (`material_name`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物资信息表';

-- ----------------------------
-- 物资入库表 - 增加物资编码字段
-- ----------------------------
ALTER TABLE `fabaosi_material_inbound` 
ADD COLUMN `material_code` varchar(100) DEFAULT NULL COMMENT '物资编码' AFTER `material_name`,
ADD KEY `idx_material_code` (`material_code`);
