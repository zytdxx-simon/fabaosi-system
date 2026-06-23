-- ============================================
-- 学修报名表单初始化脚本
-- 执行完成后,移动端学修页面即可正常报名
-- ============================================

-- 方式1: 推荐 - 在后台"表单管理"中创建表单
-- 1. 登录后台管理系统
-- 2. 进入"活动管理" -> "表单管理"
-- 3. 点击"新增表单"
-- 4. 填写表单名称:"学修报名表单"
-- 5. 表单类型选择:"学修表" (training)
-- 6. 保存后,点击"设计表单"
-- 7. 添加需要的字段:姓名、性别、手机号、身份证等
-- 8. 发布表单

-- 方式2: 使用SQL脚本初始化(如果后台无法操作)

-- 步骤1: 检查字段定义是否存在
SELECT field_code, label, widget_type, data_type
FROM fabaosi_form_field_def
WHERE field_code IN ('name', 'gender', 'phone', 'id_card', 'birthday', 'education', 'address')
  AND deleted = b'0';

-- 如果上面的查询结果为空,说明字段定义不存在,需要先创建
-- 请先执行以下脚本创建字段定义(如果已存在则跳过):
/*
INSERT INTO fabaosi_form_field_def (field_code, label, widget_type, data_type, creator, create_time, updater, update_time, deleted)
VALUES 
('name', '姓名', 'INPUT', 'STRING', 'admin', NOW(), 'admin', NOW(), b'0'),
('gender', '性别', 'SELECT', 'STRING', 'admin', NOW(), 'admin', NOW(), b'0'),
('phone', '手机号', 'INPUT', 'STRING', 'admin', NOW(), 'admin', NOW(), b'0'),
('id_card', '身份证号', 'INPUT', 'STRING', 'admin', NOW(), 'admin', NOW(), b'0'),
('birthday', '出生日期', 'DATE_PICKER', 'STRING', 'admin', NOW(), 'admin', NOW(), b'0'),
('education', '文化程度', 'SELECT', 'STRING', 'admin', NOW(), 'admin', NOW(), b'0'),
('address', '地址', 'INPUT', 'STRING', 'admin', NOW(), 'admin', NOW(), b'0');
*/

-- 步骤2: 创建学修报名表
INSERT INTO fabaosi_form (name, form_type, remark, status, creator, create_time, updater, update_time, deleted)
VALUES ('学修报名表单', 'training', '用于移动端学修课程报名', 0, 'admin', NOW(), 'admin', NOW(), b'0');

-- 步骤3: 获取表单ID
SET @form_id = LAST_INSERT_ID();

-- 步骤4: 关联字段到表单(根据实际情况调整)
-- 姓名(必填)
INSERT INTO fabaosi_form_field (form_id, field_def_id, field_code, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @form_id, id, 'name', b'1', 24, 1, 'admin', NOW(), 'admin', NOW(), b'0'
FROM fabaosi_form_field_def WHERE field_code = 'name' AND deleted = b'0' LIMIT 1;

-- 性别(必填)
INSERT INTO fabaosi_form_field (form_id, field_def_id, field_code, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @form_id, id, 'gender', b'1', 12, 2, 'admin', NOW(), 'admin', NOW(), b'0'
FROM fabaosi_form_field_def WHERE field_code = 'gender' AND deleted = b'0' LIMIT 1;

-- 手机号(必填)
INSERT INTO fabaosi_form_field (form_id, field_def_id, field_code, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @form_id, id, 'phone', b'1', 12, 3, 'admin', NOW(), 'admin', NOW(), b'0'
FROM fabaosi_form_field_def WHERE field_code = 'phone' AND deleted = b'0' LIMIT 1;

-- 身份证号(选填)
INSERT INTO fabaosi_form_field (form_id, field_def_id, field_code, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @form_id, id, 'id_card', b'0', 24, 4, 'admin', NOW(), 'admin', NOW(), b'0'
FROM fabaosi_form_field_def WHERE field_code = 'id_card' AND deleted = b'0' LIMIT 1;

-- 出生日期(选填)
INSERT INTO fabaosi_form_field (form_id, field_def_id, field_code, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @form_id, id, 'birthday', b'0', 12, 5, 'admin', NOW(), 'admin', NOW(), b'0'
FROM fabaosi_form_field_def WHERE field_code = 'birthday' AND deleted = b'0' LIMIT 1;

-- 文化程度(选填)
INSERT INTO fabaosi_form_field (form_id, field_def_id, field_code, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @form_id, id, 'education', b'0', 12, 6, 'admin', NOW(), 'admin', NOW(), b'0'
FROM fabaosi_form_field_def WHERE field_code = 'education' AND deleted = b'0' LIMIT 1;

-- 地址(选填)
INSERT INTO fabaosi_form_field (form_id, field_def_id, field_code, required, col_span, sort, creator, create_time, updater, update_time, deleted)
SELECT @form_id, id, 'address', b'0', 24, 7, 'admin', NOW(), 'admin', NOW(), b'0'
FROM fabaosi_form_field_def WHERE field_code = 'address' AND deleted = b'0' LIMIT 1;

-- 步骤5: 验证结果
SELECT 
    f.id AS form_id,
    f.name AS form_name,
    f.form_type,
    f.status,
    COUNT(ff.id) AS field_count
FROM fabaosi_form f
LEFT JOIN fabaosi_form_field ff ON f.id = ff.form_id AND ff.deleted = b'0'
WHERE f.form_type = 'training' AND f.deleted = b'0'
GROUP BY f.id, f.name, f.form_type, f.status;

SELECT 
    ff.field_code,
    ff.required,
    ff.sort
FROM fabaosi_form_field ff
WHERE ff.form_id = @form_id AND ff.deleted = b'0'
ORDER BY ff.sort;

SELECT '学修报名表单初始化完成!请刷新移动端页面后重试。' AS message;
