-- 基础字段定义（字段池）
CREATE TABLE IF NOT EXISTS `fabaosi_form_field_def` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `field_code` varchar(64) NOT NULL COMMENT '字段编码（同租户内唯一）',
    `label` varchar(64) NOT NULL COMMENT '字段显示名称',
    `widget_type` varchar(32) NOT NULL COMMENT '控件类型：INPUT/NUMBER/DATE/DATETIME/SELECT/RADIO/CHECKBOX/EDITOR',
    `data_type` varchar(16) NOT NULL COMMENT '数据类型：STRING/NUMBER/DATE/TEXT，决定提交值落到哪一列',
    `option_source` varchar(16) DEFAULT NULL COMMENT '枚举选项来源：MANUAL/DICT，仅枚举控件有值',
    `option_dict_type` varchar(64) DEFAULT NULL COMMENT '关联系统字典 type，例如 system_user_sex',
    `option_items` varchar(2048) DEFAULT NULL COMMENT '手填选项 JSON：[{"label":"红组","value":"1"}]',
    `placeholder` varchar(128) DEFAULT NULL COMMENT '占位提示',
    `default_value` varchar(255) DEFAULT NULL COMMENT '默认值',
    `max_length` int DEFAULT NULL COMMENT '最大长度（文本场景）',
    `min_value` decimal(20, 4) DEFAULT NULL COMMENT '最小值（数值场景）',
    `max_value` decimal(20, 4) DEFAULT NULL COMMENT '最大值（数值场景）',
    `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
    `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-启用 1-停用',
    `remark` varchar(255) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `uk_tenant_code` (`tenant_id`, `field_code`, `deleted`),
    KEY `idx_widget_type` (`widget_type`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='基础字段定义';
