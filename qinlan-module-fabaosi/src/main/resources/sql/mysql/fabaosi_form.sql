-- ============================================================
-- 表单管理：4 张表
--   fabaosi_form                  : 表单主表
--   fabaosi_form_field            : 表单 -> 字段 关联（含每张表单的局部配置）
--   fabaosi_form_submission       : 提交主表（一次填写一行）
--   fabaosi_form_submission_value : 提交明细（EAV，搜索/统计核心）
-- ============================================================

-- 1. 表单主表
CREATE TABLE IF NOT EXISTS `fabaosi_form` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `name` varchar(128) NOT NULL COMMENT '表单名称',
    `form_type` varchar(32) DEFAULT NULL COMMENT '表单类型（数据字典 fabaosi_form_type）',
    `remark` varchar(512) DEFAULT NULL COMMENT '备注',
    `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-启用 1-停用',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_name` (`name`),
    KEY `idx_form_type` (`form_type`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='表单主表';

-- 2. 表单 ↔ 字段关联表
CREATE TABLE IF NOT EXISTS `fabaosi_form_field` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `form_id` bigint NOT NULL COMMENT '表单编号',
    `field_def_id` bigint NOT NULL COMMENT '字段定义编号',
    `field_code` varchar(64) NOT NULL COMMENT '字段编码（冗余）',
    `label_override` varchar(64) DEFAULT NULL COMMENT '当前表单内重写的显示名称',
    `required` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否必填',
    `col_span` int NOT NULL DEFAULT 24 COMMENT '栅格列宽：12=半行 24=整行',
    `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
    `default_value_override` varchar(255) DEFAULT NULL COMMENT '当前表单内重写的默认值',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_form_id` (`form_id`),
    KEY `uk_form_field` (`form_id`, `field_def_id`, `deleted`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='表单字段关联';

-- 3. 表单提交主表
CREATE TABLE IF NOT EXISTS `fabaosi_form_submission` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `form_id` bigint NOT NULL COMMENT '表单编号',
    `biz_type` varchar(64) DEFAULT NULL COMMENT '业务类型，可选（如 activity）',
    `biz_id` bigint DEFAULT NULL COMMENT '业务编号，可选（如活动 id）',
    `submitter_user_id` bigint DEFAULT NULL COMMENT '提交人编号（可空：匿名）',
    `submit_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_form_id` (`form_id`),
    KEY `idx_biz` (`biz_type`, `biz_id`),
    KEY `idx_submit_time` (`submit_time`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='表单提交主表';

-- 4. 表单提交明细（EAV，搜索/统计核心）
CREATE TABLE IF NOT EXISTS `fabaosi_form_submission_value` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `submission_id` bigint NOT NULL COMMENT '提交主表编号',
    `form_id` bigint NOT NULL COMMENT '表单编号（冗余加速查询）',
    `field_def_id` bigint NOT NULL COMMENT '字段定义编号',
    `field_code` varchar(64) NOT NULL COMMENT '字段编码（冗余）',
    `data_type` varchar(16) NOT NULL COMMENT '数据类型：STRING/NUMBER/DATE/TEXT',
    `value_string` varchar(500) DEFAULT NULL COMMENT '字符串值（短文本/枚举单值）',
    `value_number` decimal(20, 4) DEFAULT NULL COMMENT '数值',
    `value_date` datetime DEFAULT NULL COMMENT '日期/日期时间',
    `value_text` text DEFAULT NULL COMMENT '长文本/富文本/多选 JSON 数组',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_submission` (`submission_id`),
    KEY `idx_form_field_string` (`form_id`, `field_code`, `value_string`),
    KEY `idx_form_field_number` (`form_id`, `field_code`, `value_number`),
    KEY `idx_form_field_date` (`form_id`, `field_code`, `value_date`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='表单提交明细（EAV）';
