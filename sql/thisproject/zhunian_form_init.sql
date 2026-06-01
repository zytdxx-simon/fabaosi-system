-- =============================================
-- 助念申请表单初始化 SQL
-- 作者: 法宝寺
-- 日期: 2026-06-01
-- 说明: 添加助念表单类型的数据字典和示例表单
-- =============================================

-- 1. 确认数据字典类型 fabaosi_form_type 是否存在（应该已存在）
-- 如果不存在，请取消下面的注释
-- INSERT INTO system_dict_type (name, type, status, remark, creator, create_time, updater, update_time, deleted)
-- VALUES ('法报寺-表单类型', 'fabaosi_form_type', 0, '法报寺模块-表单类型', 'admin', NOW(), 'admin', NOW(), 0);

-- 2. 确认数据字典中是否已有 'zhunian' 选项
-- 查看现有字典数据
SELECT * FROM system_dict_data WHERE dict_type = 'fabaosi_form_type';

-- 如果没有 'zhunian' 选项，请取消下面的注释并执行
-- INSERT INTO system_dict_data (sort, label, value, dict_type, status, color_type, css_class, remark, creator, create_time, updater, update_time, deleted)
-- VALUES (10, '助念表', 'ZHUNIAN', 'fabaosi_form_type', 0, 'danger', '', '助念申请表单', 'admin', NOW(), 'admin', NOW(), 0);

-- 3. 创建助念申请表单（form_type = 'zhunian'）
-- 注意：这里的字段需要根据实际需求调整
INSERT INTO fabaosi_form (name, form_type, remark, status, creator, create_time, updater, update_time, deleted)
VALUES ('助念申请表', 'zhunian', '用于移动端助念申请', 0, 'admin', NOW(), 'admin', NOW(), 0);

-- 4. 获取刚插入的表单 ID（用于后续插入字段）
SET @zhunian_form_id = LAST_INSERT_ID();

-- 5. 添加助念表单字段（示例字段，根据实际需求调整）
-- 注意：需要先确保 fabaosi_form_field_def 表中已有这些基础字段定义

-- 姓名字段
INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @zhunian_form_id, id, NULL, 1, 12, 1, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'name' AND status = 0
LIMIT 1;

-- 性别字段
INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @zhunian_form_id, id, NULL, 1, 12, 2, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'gender' AND status = 0
LIMIT 1;

-- 手机号字段
INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @zhunian_form_id, id, NULL, 1, 12, 3, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'mobile' AND status = 0
LIMIT 1;

-- 逝者姓名
INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @zhunian_form_id, id, '逝者姓名', 1, 12, 4, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'deceased_name' AND status = 0
LIMIT 1;

-- 如果不存在，需要先创建这个字段定义
-- INSERT INTO fabaosi_form_field_def (field_code, label, widget_type, data_type, option_source, option_dict_type, option_items, placeholder, default_value, max_length, min_value, max_value, sort, status, remark, creator, create_time, updater, update_time, deleted)
-- SELECT 'deceased_name', '逝者姓名', 'TEXT', 'STRING', NULL, NULL, NULL, '请输入逝者姓名', NULL, 50, NULL, NULL, 0, 0, NULL, 'admin', NOW(), 'admin', NOW(), 0
-- FROM DUAL
-- WHERE NOT EXISTS (SELECT 1 FROM fabaosi_form_field_def WHERE field_code = 'deceased_name');

-- 助念日期
INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @zhunian_form_id, id, '助念日期', 1, 12, 5, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'zhunian_date' AND status = 0
LIMIT 1;

-- 如果不存在，需要先创建这个字段定义
-- INSERT INTO fabaosi_form_field_def (field_code, label, widget_type, data_type, option_source, option_dict_type, option_items, placeholder, default_value, max_length, min_value, max_value, sort, status, remark, creator, create_time, updater, update_time, deleted)
-- SELECT 'zhunian_date', '助念日期', 'DATE', 'DATE', NULL, NULL, NULL, '请选择助念日期', NULL, NULL, NULL, NULL, 0, 0, NULL, 'admin', NOW(), 'admin', NOW(), 0
-- FROM DUAL
-- WHERE NOT EXISTS (SELECT 1 FROM fabaosi_form_field_def WHERE field_code = 'zhunian_date');

-- 助念地址
INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @zhunian_form_id, id, '助念地址', 1, 24, 6, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'zhunian_address' AND status = 0
LIMIT 1;

-- 如果不存在，需要先创建这个字段定义
-- INSERT INTO fabaosi_form_field_def (field_code, label, widget_type, data_type, option_source, option_dict_type, option_items, placeholder, default_value, max_length, min_value, max_value, sort, status, remark, creator, create_time, updater, update_time, deleted)
-- SELECT 'zhunian_address', '助念地址', 'TEXTAREA', 'STRING', NULL, NULL, NULL, '请输入详细助念地址', NULL, 200, NULL, NULL, 0, 0, NULL, 'admin', NOW(), 'admin', NOW(), 0
-- FROM DUAL
-- WHERE NOT EXISTS (SELECT 1 FROM fabaosi_form_field_def WHERE field_code = 'zhunian_address');

-- 备注字段
INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @zhunian_form_id, id, '备注说明', 0, 24, 7, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'remark' AND status = 0
LIMIT 1;

-- 查询确认
SELECT '助念表单创建完成' AS message;
SELECT @zhunian_form_id AS form_id;
SELECT * FROM fabaosi_form WHERE form_type = 'zhunian';
SELECT f.* FROM fabaosi_form_field f WHERE f.form_id = @zhunian_form_id ORDER BY f.sort;
