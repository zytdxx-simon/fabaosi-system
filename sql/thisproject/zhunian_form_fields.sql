-- =============================================
-- 助念表单字段配置脚本
-- 作者: 法宝寺
-- 日期: 2026-06-01
-- 说明: 为 form_type='zhunian' 的表单添加字段
-- =============================================

-- 1. 先查询助念表单的 ID
SELECT id, name, form_type, status FROM fabaosi_form WHERE form_type = 'zhunian';

-- 2. 查看现有的基础字段定义（可选，用于了解可用字段）
SELECT id, field_code, label, widget_type, data_type, status 
FROM fabaosi_form_field_def 
WHERE status = 0 
ORDER BY sort;

-- 3. 设置助念表单 ID（请根据实际情况修改，或者手动替换下面的 @zhunian_form_id）
-- 自动获取：
SET @zhunian_form_id = (SELECT id FROM fabaosi_form WHERE form_type = 'zhunian' LIMIT 1);

-- 如果上面的自动获取失败，请手动设置（替换 123 为实际的表单 ID）：
-- SET @zhunian_form_id = 123;

-- 4. 清空该表单已有的字段配置（如果需要重新配置）
-- DELETE FROM fabaosi_form_field WHERE form_id = @zhunian_form_id;

-- 5. 添加助念表单字段
-- 注意：以下字段基于常见助念申请场景，您可以根据实际需求调整

-- ===== 第1行：申请人信息 =====

-- 1.1 申请人姓名（必填，半宽）
INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @zhunian_form_id, id, '申请人姓名', 1, 12, 1, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'name' AND status = 0
LIMIT 1;

-- 1.2 性别（必填，半宽）
INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @zhunian_form_id, id, '性别', 1, 12, 2, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'gender' AND status = 0
LIMIT 1;

-- 1.3 手机号（必填，半宽）
INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @zhunian_form_id, id, '联系电话', 1, 12, 3, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'mobile' AND status = 0
LIMIT 1;

-- 1.4 与逝者关系（必填，半宽）- 如果不存在这个字段定义，需要先创建
INSERT INTO fabaosi_form_field_def (field_code, label, widget_type, data_type, option_source, option_dict_type, option_items, placeholder, default_value, max_length, min_value, max_value, sort, status, remark, creator, create_time, updater, update_time, deleted)
SELECT 'relationship', '与逝者关系', 'SELECT', 'STRING', 'MANUAL', NULL, 
       '[{"label":"本人","value":"本人"},{"label":"父母","value":"父母"},{"label":"子女","value":"子女"},{"label":"配偶","value":"配偶"},{"label":"亲属","value":"亲属"},{"label":"朋友","value":"朋友"},{"label":"其他","value":"其他"}]',
       '请选择与逝者的关系', NULL, NULL, NULL, NULL, 0, 0, NULL, 'admin', NOW(), 'admin', NOW(), 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM fabaosi_form_field_def WHERE field_code = 'relationship');

INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @zhunian_form_id, id, '与逝者关系', 1, 12, 4, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'relationship' AND status = 0
LIMIT 1;

-- ===== 第2行：逝者信息 =====

-- 2.1 逝者姓名（必填，全宽）
INSERT INTO fabaosi_form_field_def (field_code, label, widget_type, data_type, option_source, option_dict_type, option_items, placeholder, default_value, max_length, min_value, max_value, sort, status, remark, creator, create_time, updater, update_time, deleted)
SELECT 'deceased_name', '逝者姓名', 'TEXT', 'STRING', NULL, NULL, NULL, '请输入逝者姓名', NULL, 50, NULL, NULL, 0, 0, NULL, 'admin', NOW(), 'admin', NOW(), 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM fabaosi_form_field_def WHERE field_code = 'deceased_name');

INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @zhunian_form_id, id, '逝者姓名', 1, 24, 5, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'deceased_name' AND status = 0
LIMIT 1;

-- 2.2 逝者性别（必填，半宽）
INSERT INTO fabaosi_form_field_def (field_code, label, widget_type, data_type, option_source, option_dict_type, option_items, placeholder, default_value, max_length, min_value, max_value, sort, status, remark, creator, create_time, updater, update_time, deleted)
SELECT 'deceased_gender', '逝者性别', 'RADIO', 'STRING', 'MANUAL', NULL, 
       '[{"label":"男","value":"MAN"},{"label":"女","value":"WOMAN"}]',
       '请选择逝者性别', NULL, NULL, NULL, NULL, 0, 0, NULL, 'admin', NOW(), 'admin', NOW(), 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM fabaosi_form_field_def WHERE field_code = 'deceased_gender');

INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @zhunian_form_id, id, '逝者性别', 1, 12, 6, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'deceased_gender' AND status = 0
LIMIT 1;

-- 2.3 逝者年龄（选填，半宽）
INSERT INTO fabaosi_form_field_def (field_code, label, widget_type, data_type, option_source, option_dict_type, option_items, placeholder, default_value, max_length, min_value, max_value, sort, status, remark, creator, create_time, updater, update_time, deleted)
SELECT 'deceased_age', '逝者年龄', 'NUMBER', 'NUMBER', NULL, NULL, NULL, '请输入逝者年龄', NULL, 3, 0, 150, 0, 0, NULL, 'admin', NOW(), 'admin', NOW(), 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM fabaosi_form_field_def WHERE field_code = 'deceased_age');

INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @zhunian_form_id, id, '逝者年龄', 0, 12, 7, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'deceased_age' AND status = 0
LIMIT 1;

-- ===== 第3行：助念信息 =====

-- 3.1 助念日期（必填，半宽）
INSERT INTO fabaosi_form_field_def (field_code, label, widget_type, data_type, option_source, option_dict_type, option_items, placeholder, default_value, max_length, min_value, max_value, sort, status, remark, creator, create_time, updater, update_time, deleted)
SELECT 'zhunian_date', '助念日期', 'DATE', 'DATE', NULL, NULL, NULL, '请选择助念日期', NULL, NULL, NULL, NULL, 0, 0, NULL, 'admin', NOW(), 'admin', NOW(), 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM fabaosi_form_field_def WHERE field_code = 'zhunian_date');

INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @zhunian_form_id, id, '助念日期', 1, 12, 8, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'zhunian_date' AND status = 0
LIMIT 1;

-- 3.2 助念时间（选填，半宽）- 时间段选择
INSERT INTO fabaosi_form_field_def (field_code, label, widget_type, data_type, option_source, option_dict_type, option_items, placeholder, default_value, max_length, min_value, max_value, sort, status, remark, creator, create_time, updater, update_time, deleted)
SELECT 'zhunian_time', '助念时间', 'SELECT', 'STRING', 'MANUAL', NULL, 
       '[{"label":"上午","value":"上午"},{"label":"下午","value":"下午"},{"label":"晚上","value":"晚上"},{"label":"全天","value":"全天"}]',
       '请选择助念时间', NULL, NULL, NULL, NULL, 0, 0, NULL, 'admin', NOW(), 'admin', NOW(), 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM fabaosi_form_field_def WHERE field_code = 'zhunian_time');

INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @zhunian_form_id, id, '助念时间', 0, 12, 9, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'zhunian_time' AND status = 0
LIMIT 1;

-- 3.3 助念地址（必填，全宽）
INSERT INTO fabaosi_form_field_def (field_code, label, widget_type, data_type, option_source, option_dict_type, option_items, placeholder, default_value, max_length, min_value, max_value, sort, status, remark, creator, create_time, updater, update_time, deleted)
SELECT 'zhunian_address', '助念地址', 'TEXTAREA', 'STRING', NULL, NULL, NULL, '请输入详细的助念地址（包括省市区、街道、门牌号等）', NULL, 200, NULL, NULL, 0, 0, NULL, 'admin', NOW(), 'admin', NOW(), 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM fabaosi_form_field_def WHERE field_code = 'zhunian_address');

INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @zhunian_form_id, id, '助念地址', 1, 24, 10, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'zhunian_address' AND status = 0
LIMIT 1;

-- ===== 第4行：补充信息 =====

-- 4.1 预计参加人数（选填，半宽）
INSERT INTO fabaosi_form_field_def (field_code, label, widget_type, data_type, option_source, option_dict_type, option_items, placeholder, default_value, max_length, min_value, max_value, sort, status, remark, creator, create_time, updater, update_time, deleted)
SELECT 'participant_count', '预计参加人数', 'NUMBER', 'NUMBER', NULL, NULL, NULL, '请输入预计参加助念的人数', NULL, NULL, 1, 100, 0, 0, NULL, 'admin', NOW(), 'admin', NOW(), 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM fabaosi_form_field_def WHERE field_code = 'participant_count');

INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @zhunian_form_id, id, '预计参加人数', 0, 12, 11, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'participant_count' AND status = 0
LIMIT 1;

-- 4.2 是否需要接引（选填，半宽）
INSERT INTO fabaosi_form_field_def (field_code, label, widget_type, data_type, option_source, option_dict_type, option_items, placeholder, default_value, max_length, min_value, max_value, sort, status, remark, creator, create_time, updater, update_time, deleted)
SELECT 'need_pickup', '是否需要接引', 'RADIO', 'STRING', 'MANUAL', NULL, 
       '[{"label":"需要","value":"是"},{"label":"不需要","value":"否"}]',
       '请选择是否需要法师接引', NULL, NULL, NULL, NULL, 0, 0, NULL, 'admin', NOW(), 'admin', NOW(), 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM fabaosi_form_field_def WHERE field_code = 'need_pickup');

INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @zhunian_form_id, id, '是否需要接引', 0, 12, 12, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'need_pickup' AND status = 0
LIMIT 1;

-- 4.3 备注说明（选填，全宽）
INSERT INTO fabaosi_form_field (form_id, field_def_id, label_override, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @zhunian_form_id, id, '备注说明', 0, 24, 13, 'admin', NOW(), 'admin', NOW(), 0
FROM fabaosi_form_field_def 
WHERE field_code = 'remark' AND status = 0
LIMIT 1;

-- =============================================
-- 查询验证结果
-- =============================================

-- 显示表单信息
SELECT '=== 助念表单信息 ===' AS title;
SELECT id, name, form_type, status, creator, create_time 
FROM fabaosi_form 
WHERE form_type = 'zhunian';

-- 显示字段配置
SELECT '=== 助念表单字段配置 ===' AS title;
SELECT 
    f.sort AS '排序',
    d.field_code AS '字段编码',
    f.label_override AS '显示名称',
    d.widget_type AS '控件类型',
    d.data_type AS '数据类型',
    f.required AS '是否必填',
    CASE f.col_span WHEN 12 THEN '半宽' WHEN 24 THEN '全宽' ELSE '其他' END AS '宽度',
    d.placeholder AS '占位提示'
FROM fabaosi_form_field f
LEFT JOIN fabaosi_form_field_def d ON f.field_def_id = d.id
WHERE f.form_id = @zhunian_form_id
ORDER BY f.sort;

-- 统计字段数量
SELECT '=== 统计信息 ===' AS title;
SELECT 
    COUNT(*) AS '字段总数',
    SUM(CASE WHEN f.required = 1 THEN 1 ELSE 0 END) AS '必填字段数',
    SUM(CASE WHEN f.required = 0 THEN 1 ELSE 0 END) AS '选填字段数'
FROM fabaosi_form_field f
WHERE f.form_id = @zhunian_form_id;

SELECT '✅ 助念表单字段配置完成！' AS message;
