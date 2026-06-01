-- 添加文化程度数据字典
-- 字典类型：fabaosi_education

-- 1. 插入字典类型
INSERT INTO `system_dict_type` (`name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `deleted_time`)
VALUES ('文化程度', 'fabaosi_education', 0, '用户文化程度字典', '1', NOW(), '1', NOW(), 0, '0001-01-01 00:00:00')
ON DUPLICATE KEY UPDATE `name` = '文化程度', `remark` = '用户文化程度字典', `updater` = '1', `update_time` = NOW();

-- 2. 插入字典数据
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, '小学', 'primary_school', 'fabaosi_education', 0, '', '', '小学', '1', NOW(), '1', NOW(), 0),
(2, '初中', 'junior_high_school', 'fabaosi_education', 0, '', '', '初中', '1', NOW(), '1', NOW(), 0),
(3, '高中', 'senior_high_school', 'fabaosi_education', 0, '', '', '高中', '1', NOW(), '1', NOW(), 0),
(4, '中专', 'secondary_specialized', 'fabaosi_education', 0, '', '', '中等专业学校', '1', NOW(), '1', NOW(), 0),
(5, '大专', 'junior_college', 'fabaosi_education', 0, '', '', '大学专科', '1', NOW(), '1', NOW(), 0),
(6, '本科', 'bachelor', 'fabaosi_education', 0, '', '', '大学本科', '1', NOW(), '1', NOW(), 0),
(7, '硕士', 'master', 'fabaosi_education', 0, '', '', '硕士研究生', '1', NOW(), '1', NOW(), 0),
(8, '博士', 'doctor', 'fabaosi_education', 0, '', '', '博士研究生', '1', NOW(), '1', NOW(), 0)
ON DUPLICATE KEY UPDATE `sort` = VALUES(`sort`), `updater` = '1', `update_time` = NOW();
