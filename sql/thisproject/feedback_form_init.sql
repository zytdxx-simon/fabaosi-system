-- =============================================
-- 信息上报表单初始化 SQL
-- 作者: 法宝寺
-- 日期: 2026-06-02
-- 说明: 添加信息上报表单类型的数据字典和表单
-- =============================================

-- 1. 创建字典类型 fabaosi_feedback_type（信息上报类型）
-- 如果已存在请跳过
INSERT INTO system_dict_type (name, type, status, remark, creator, create_time, updater, update_time, deleted)
SELECT '信息上报类型', 'fabaosi_feedback_type', 0, '法报寺-信息上报类型', 'admin', NOW(), 'admin', NOW(), 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM system_dict_type WHERE type = 'fabaosi_feedback_type');

-- 2. 添加信息上报类型字典数据项
INSERT INTO system_dict_data (sort, label, value, dict_type, status, color_type, css_class, remark, creator, create_time, updater, update_time, deleted)
SELECT 1, '建议反馈', 'suggestion', 'fabaosi_feedback_type', 0, 'primary', '', '建议反馈类型', 'admin', NOW(), 'admin', NOW(), 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE dict_type = 'fabaosi_feedback_type' AND value = 'suggestion');

INSERT INTO system_dict_data (sort, label, value, dict_type, status, color_type, css_class, remark, creator, create_time, updater, update_time, deleted)
SELECT 2, '问题报告', 'bug_report', 'fabaosi_feedback_type', 0, 'danger', '', '问题报告类型', 'admin', NOW(), 'admin', NOW(), 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE dict_type = 'fabaosi_feedback_type' AND value = 'bug_report');

INSERT INTO system_dict_data (sort, label, value, dict_type, status, color_type, css_class, remark, creator, create_time, updater, update_time, deleted)
SELECT 3, '其他', 'other', 'fabaosi_feedback_type', 0, 'info', '', '其他类型', 'admin', NOW(), 'admin', NOW(), 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE dict_type = 'fabaosi_feedback_type' AND value = 'other');

-- 3. 确认数据字典 fabaosi_form_type 中是否已有 'feedback' 选项
SELECT * FROM system_dict_data WHERE dict_type = 'fabaosi_form_type';

-- 如果没有 'feedback' 选项，请取消下面的注释并执行
-- INSERT INTO system_dict_data (sort, label, value, dict_type, status, color_type, css_class, remark, creator, create_time, updater, update_time, deleted)
-- VALUES (20, '信息上报表', 'feedback', 'fabaosi_form_type', 0, 'warning', '', '信息上报表单', 'admin', NOW(), 'admin', NOW(), 0);

-- 4. 创建信息上报表单（form_type = 'feedback'）
INSERT INTO fabaosi_form (name, form_type, remark, status, creator, create_time, updater, update_time, deleted)
VALUES ('信息上报表', 'feedback', '用于移动端信息上报', 0, 'admin', NOW(), 'admin', NOW(), 0);

-- 5. 获取刚插入的表单 ID
SET @feedback_form_id = LAST_INSERT_ID();

-- 6. 添加信息上报表单字段

-- 姓名字段（必填）
INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @feedback_form_id, id, NULL, 1, 12, 1, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'name' AND status = 0
LIMIT 1;

-- 手机号字段（必填）
INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @feedback_form_id, id, NULL, 1, 12, 2, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'mobile' AND status = 0
LIMIT 1;

-- 上报类型（选择器，使用数据字典 fabaosi_feedback_type）
-- 如果不存在字段定义，先创建
INSERT INTO fabaosi_form_field_def (field_code, label, widget_type, data_type, option_source, option_dict_type, option_items, placeholder, default_value, max_length, min_value, max_value, sort, status, remark, creator, create_time, updater, update_time, deleted)
SELECT 'feedback_type', '上报类型', 'SELECT', 'STRING', 'DICT', 'fabaosi_feedback_type', NULL, '请选择上报类型', NULL, NULL, NULL, NULL, 0, 0, NULL, 'admin', NOW(), 'admin', NOW(), 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM fabaosi_form_field_def WHERE field_code = 'feedback_type');

INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @feedback_form_id, id, NULL, 1, 12, 3, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'feedback_type' AND status = 0
LIMIT 1;

-- 上报内容（文本域，必填）
INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @feedback_form_id, id, NULL, 1, 24, 4, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'feedback_content' AND status = 0
LIMIT 1;

-- 如果不存在字段定义，先创建
INSERT INTO fabaosi_form_field_def (field_code, label, widget_type, data_type, option_source, option_dict_type, option_items, placeholder, default_value, max_length, min_value, max_value, sort, status, remark, creator, create_time, updater, update_time, deleted)
SELECT 'feedback_content', '上报内容', 'TEXTAREA', 'STRING', NULL, NULL, NULL, '请详细描述上报内容', NULL, 500, NULL, NULL, 0, 0, NULL, 'admin', NOW(), 'admin', NOW(), 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM fabaosi_form_field_def WHERE field_code = 'feedback_content');

-- 查询确认
SELECT '信息上报表单创建完成' AS message;
SELECT @feedback_form_id AS form_id;
SELECT * FROM fabaosi_form WHERE form_type = 'feedback';
SELECT f.* FROM fabaosi_form_field f WHERE f.form_id = @feedback_form_id ORDER BY f.sort;
