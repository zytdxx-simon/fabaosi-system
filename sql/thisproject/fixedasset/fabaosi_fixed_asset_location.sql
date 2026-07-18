-- 固定资产地点分类表
CREATE TABLE IF NOT EXISTS `fabaosi_fixed_asset_location` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `parent_id` bigint DEFAULT NULL COMMENT '父地点ID（NULL=根节点）',
  `name` varchar(100) NOT NULL COMMENT '地点名称',
  `sort` int DEFAULT 0 COMMENT '排序',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_dept_id` (`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='固定资产地点分类表';

-- 地点表增加dept_id字段
ALTER TABLE `fabaosi_fixed_asset_location` ADD COLUMN `dept_id` bigint DEFAULT NULL COMMENT '所属部门ID' AFTER `id`;

-- 固定资产表增加location_id字段
-- 固定资产表增加location_id字段
ALTER TABLE `fabaosi_fixed_asset` ADD column `location_id` bigint DEFAULT NULL COMMENT '使用/保管地点ID' AFTER `location`;
ALTER TABLE `fabaosi_fixed_asset` ADD INDEX `idx_location_id` (`location_id`);
