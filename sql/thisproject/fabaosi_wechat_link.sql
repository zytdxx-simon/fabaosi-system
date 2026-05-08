-- 公众号链接表
CREATE TABLE IF NOT EXISTS `fabaosi_wechat_link` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `name` varchar(128) NOT NULL COMMENT '链接名称',
    `url` varchar(512) NOT NULL COMMENT '链接URL',
    `params` varchar(2048) DEFAULT NULL COMMENT '链接参数（JSON格式）',
    `remark` varchar(512) DEFAULT NULL COMMENT '备注',
    `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-启用 1-停用',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`),
    KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公众号链接表';
