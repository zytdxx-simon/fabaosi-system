
-- 物资入库变更记录表
CREATE TABLE `fabaosi_material_inbound_change` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录编号',
  `inbound_id` bigint NOT NULL COMMENT '入库编号',
  `modifier_id` bigint DEFAULT NULL COMMENT '修改人ID',
  `modifier_name` varchar(64) DEFAULT NULL COMMENT '修改人姓名',
  `modify_time` datetime NOT NULL COMMENT '修改时间',
  `before_stock` int NOT NULL COMMENT '修改前库存',
  `after_stock` int NOT NULL COMMENT '修改后库存',
  `remark` varchar(500) DEFAULT NULL COMMENT '变更原因',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_inbound_id` (`inbound_id`) COMMENT '按入库编号索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物资入库变更记录表';


ALTER TABLE `fabaosi_material_inbound_change`
  ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号' AFTER `remark`,
  ADD COLUMN `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER `create_time`,
  ADD COLUMN `creator` varchar(64) DEFAULT '' COMMENT '创建者' AFTER `update_time`,
  ADD COLUMN `updater` varchar(64) DEFAULT '' COMMENT '更新者' AFTER `creator`,
  ADD COLUMN `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除' AFTER `updater`;