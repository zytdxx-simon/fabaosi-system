-- ----------------------------
-- 库房管理表
-- ----------------------------
DROP TABLE IF EXISTS `fabaosi_warehouse`;
CREATE TABLE `fabaosi_warehouse` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '库房编号',
    `warehouse_code` varchar(50) NOT NULL COMMENT '库房编码',
    `warehouse_name` varchar(200) NOT NULL COMMENT '库房名称',
    `warehouse_type` varchar(50) NOT NULL COMMENT '库房类型（原料库/半成品库/成品库/备件库）',
    `location` varchar(500) DEFAULT NULL COMMENT '位置',
    `dept_id` bigint DEFAULT NULL COMMENT '所属部门ID',
    `manager` varchar(100) DEFAULT NULL COMMENT '负责人',
    `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
    `status` tinyint NOT NULL DEFAULT 0 COMMENT '库房状态（0启用 1停用）',
    `temperature_humidity` varchar(200) DEFAULT NULL COMMENT '温湿度要求',
    `check_cycle` int DEFAULT NULL COMMENT '盘点周期（天）',
    `max_capacity` decimal(10,2) DEFAULT NULL COMMENT '最大容量',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_warehouse_code` (`warehouse_code`),
    KEY `idx_warehouse_type` (`warehouse_type`),
    KEY `idx_dept_id` (`dept_id`),
    KEY `idx_status` (`status`),
    KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库房管理表';
