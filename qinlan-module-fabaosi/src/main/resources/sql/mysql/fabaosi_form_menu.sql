-- ============================================================
-- 表单管理 + 基础字段管理 菜单/按钮权限/数据字典
-- 说明：
-- 1. 可重复执行：已存在的菜单/按钮/字典不会重复插入。
-- 2. 自动给已经拥有"活动发布"页面菜单的角色补齐"表单管理"
--    "基础字段管理"两个菜单的查询权限及其按钮权限。
-- ============================================================

-- 一级目录：活动管理（与 fabaosi_activity_menu.sql 共享，幂等）
SET @activity_catalog_id := (
    SELECT id FROM system_menu
    WHERE deleted = b'0' AND parent_id = 0 AND name = '活动管理'
    LIMIT 1
);

INSERT INTO system_menu (
    name, permission, type, sort, parent_id,
    path, icon, component, component_name,
    status, visible, keep_alive, always_show,
    creator, create_time, updater, update_time, deleted
)
SELECT
    '活动管理', '', 1, 90, 0,
    '/fabaosi', 'ep:calendar', NULL, NULL,
    0, b'1', b'1', b'1',
    'admin', NOW(), 'admin', NOW(), b'0'
WHERE @activity_catalog_id IS NULL;

SET @activity_catalog_id := COALESCE(@activity_catalog_id, LAST_INSERT_ID());

-- ============================================================
-- 二级菜单：基础字段管理
-- ============================================================
SET @field_menu_id := (
    SELECT id FROM system_menu
    WHERE deleted = b'0'
      AND type = 2
      AND (component = 'fabaosi/form-field/index' OR permission = 'fabaosi:form-field:query')
    LIMIT 1
);

INSERT INTO system_menu (
    name, permission, type, sort, parent_id,
    path, icon, component, component_name,
    status, visible, keep_alive, always_show,
    creator, create_time, updater, update_time, deleted
)
SELECT
    '基础字段管理', 'fabaosi:form-field:query', 2, 10, @activity_catalog_id,
    'form-field', 'ep:menu', 'fabaosi/form-field/index', 'FabaosiFormField',
    0, b'1', b'1', b'1',
    'admin', NOW(), 'admin', NOW(), b'0'
WHERE @field_menu_id IS NULL;

SET @field_menu_id := COALESCE(@field_menu_id, LAST_INSERT_ID());

UPDATE system_menu
SET name = '基础字段管理',
    permission = 'fabaosi:form-field:query',
    component = 'fabaosi/form-field/index',
    component_name = 'FabaosiFormField',
    update_time = NOW()
WHERE id = @field_menu_id;

-- 基础字段管理 按钮权限
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '基础字段查询', 'fabaosi:form-field:query', 3, 1, @field_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @field_menu_id AND permission = 'fabaosi:form-field:query');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '基础字段新增', 'fabaosi:form-field:create', 3, 2, @field_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @field_menu_id AND permission = 'fabaosi:form-field:create');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '基础字段修改', 'fabaosi:form-field:update', 3, 3, @field_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @field_menu_id AND permission = 'fabaosi:form-field:update');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '基础字段删除', 'fabaosi:form-field:delete', 3, 4, @field_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @field_menu_id AND permission = 'fabaosi:form-field:delete');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '基础字段导出', 'fabaosi:form-field:export', 3, 5, @field_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @field_menu_id AND permission = 'fabaosi:form-field:export');

-- ============================================================
-- 二级菜单：表单管理
-- ============================================================
SET @form_menu_id := (
    SELECT id FROM system_menu
    WHERE deleted = b'0'
      AND type = 2
      AND (component = 'fabaosi/form/index' OR permission = 'fabaosi:form:query')
    LIMIT 1
);

INSERT INTO system_menu (
    name, permission, type, sort, parent_id,
    path, icon, component, component_name,
    status, visible, keep_alive, always_show,
    creator, create_time, updater, update_time, deleted
)
SELECT
    '表单管理', 'fabaosi:form:query', 2, 11, @activity_catalog_id,
    'form', 'ep:document', 'fabaosi/form/index', 'FabaosiForm',
    0, b'1', b'1', b'1',
    'admin', NOW(), 'admin', NOW(), b'0'
WHERE @form_menu_id IS NULL;

SET @form_menu_id := COALESCE(@form_menu_id, LAST_INSERT_ID());

UPDATE system_menu
SET name = '表单管理',
    permission = 'fabaosi:form:query',
    component = 'fabaosi/form/index',
    component_name = 'FabaosiForm',
    update_time = NOW()
WHERE id = @form_menu_id;

-- 表单管理 按钮权限
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '表单查询', 'fabaosi:form:query', 3, 1, @form_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @form_menu_id AND permission = 'fabaosi:form:query');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '表单新增', 'fabaosi:form:create', 3, 2, @form_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @form_menu_id AND permission = 'fabaosi:form:create');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '表单修改', 'fabaosi:form:update', 3, 3, @form_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @form_menu_id AND permission = 'fabaosi:form:update');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '表单删除', 'fabaosi:form:delete', 3, 4, @form_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @form_menu_id AND permission = 'fabaosi:form:delete');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '表单导出', 'fabaosi:form:export', 3, 5, @form_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @form_menu_id AND permission = 'fabaosi:form:export');

-- 表单提交相关按钮权限（也挂在表单管理菜单下，用于权限控制；不显示在菜单树）
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '提交记录查询', 'fabaosi:form:submission:query', 3, 10, @form_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @form_menu_id AND permission = 'fabaosi:form:submission:query');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '提交记录导出', 'fabaosi:form:submission:export', 3, 11, @form_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @form_menu_id AND permission = 'fabaosi:form:submission:export');

-- ============================================================
-- 给已经拥有"活动发布"页面菜单的角色补齐两个新菜单及全部按钮权限
-- ============================================================
SET @activity_publish_menu_id := (
    SELECT id FROM system_menu
    WHERE deleted = b'0'
      AND type = 2
      AND (component = 'fabaosi/activity/index' OR permission = 'fabaosi:activity:query')
    LIMIT 1
);

INSERT INTO system_role_menu (
    role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id
)
SELECT DISTINCT rm.role_id, m.id, 'admin', NOW(), 'admin', NOW(), b'0', rm.tenant_id
FROM system_role_menu rm
JOIN system_menu m
    ON m.deleted = b'0'
   AND ( m.id = @field_menu_id
      OR m.id = @form_menu_id
      OR m.parent_id = @field_menu_id
      OR m.parent_id = @form_menu_id )
WHERE rm.deleted = b'0'
  AND rm.menu_id = @activity_publish_menu_id
  AND @activity_publish_menu_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1
      FROM system_role_menu existed
      WHERE existed.deleted = b'0'
        AND existed.role_id = rm.role_id
        AND existed.menu_id = m.id
        AND existed.tenant_id = rm.tenant_id
  );

-- ============================================================
-- 数据字典：fabaosi_form_type（表单类型）
-- ============================================================
INSERT INTO system_dict_type (
    name, type, status, remark, deleted_time,
    creator, create_time, updater, update_time, deleted
)
SELECT '法报寺-表单类型', 'fabaosi_form_type', 0, '法报寺模块-表单类型', '1970-01-01 00:00:00',
       'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_dict_type WHERE deleted = b'0' AND type = 'fabaosi_form_type'
);

-- 字典明细
INSERT INTO system_dict_data (
    sort, label, value, dict_type, status, color_type, css_class, remark,
    creator, create_time, updater, update_time, deleted
)
SELECT 1, '报名表', 'REGISTRATION', 'fabaosi_form_type', 0, 'primary', '', '报名/活动报名表',
       'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE deleted = b'0' AND dict_type = 'fabaosi_form_type' AND value = 'REGISTRATION');

INSERT INTO system_dict_data (
    sort, label, value, dict_type, status, color_type, css_class, remark,
    creator, create_time, updater, update_time, deleted
)
SELECT 2, '调查表', 'SURVEY', 'fabaosi_form_type', 0, 'success', '', '问卷调查',
       'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE deleted = b'0' AND dict_type = 'fabaosi_form_type' AND value = 'SURVEY');

INSERT INTO system_dict_data (
    sort, label, value, dict_type, status, color_type, css_class, remark,
    creator, create_time, updater, update_time, deleted
)
SELECT 3, '反馈表', 'FEEDBACK', 'fabaosi_form_type', 0, 'warning', '', '意见反馈',
       'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE deleted = b'0' AND dict_type = 'fabaosi_form_type' AND value = 'FEEDBACK');

INSERT INTO system_dict_data (
    sort, label, value, dict_type, status, color_type, css_class, remark,
    creator, create_time, updater, update_time, deleted
)
SELECT 9, '其他', 'OTHER', 'fabaosi_form_type', 0, 'info', '', '',
       'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE deleted = b'0' AND dict_type = 'fabaosi_form_type' AND value = 'OTHER');
