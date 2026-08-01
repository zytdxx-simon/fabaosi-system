-- 活动发布菜单和按钮权限
-- 说明：
-- 1. 可重复执行：已存在的菜单/按钮不会重复插入。
-- 2. 如果角色已拥有“活动发布”页面菜单，会自动补齐查询/新增/修改/删除/导出按钮权限。

-- 一级目录：活动管理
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

-- 二级菜单：活动发布
SET @activity_menu_id := (
    SELECT id FROM system_menu
    WHERE deleted = b'0'
      AND type = 2
      AND (component = 'fabaosi/activity/index' OR permission = 'fabaosi:activity:query')
    LIMIT 1
);

INSERT INTO system_menu (
    name, permission, type, sort, parent_id,
    path, icon, component, component_name,
    status, visible, keep_alive, always_show,
    creator, create_time, updater, update_time, deleted
)
SELECT
    '活动发布', 'fabaosi:activity:query', 2, 1, @activity_catalog_id,
    'activity', 'ep:calendar', 'fabaosi/activity/index', 'FabaosiActivity',
    0, b'1', b'1', b'1',
    'admin', NOW(), 'admin', NOW(), b'0'
WHERE @activity_menu_id IS NULL;

SET @activity_menu_id := COALESCE(@activity_menu_id, LAST_INSERT_ID());

-- 已经存在页面菜单时，修正关键路由信息和查询权限
UPDATE system_menu
SET name = '活动发布',
    permission = 'fabaosi:activity:query',
    component = 'fabaosi/activity/index',
    component_name = 'FabaosiActivity',
    update_time = NOW()
WHERE id = @activity_menu_id;

-- 按钮权限
INSERT INTO system_menu (
    name, permission, type, sort, parent_id,
    path, icon, component, component_name,
    status, visible, keep_alive, always_show,
    creator, create_time, updater, update_time, deleted
)
SELECT '活动发布查询', 'fabaosi:activity:query', 3, 1, @activity_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @activity_menu_id AND permission = 'fabaosi:activity:query'
);

INSERT INTO system_menu (
    name, permission, type, sort, parent_id,
    path, icon, component, component_name,
    status, visible, keep_alive, always_show,
    creator, create_time, updater, update_time, deleted
)
SELECT '活动发布新增', 'fabaosi:activity:create', 3, 2, @activity_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @activity_menu_id AND permission = 'fabaosi:activity:create'
);

INSERT INTO system_menu (
    name, permission, type, sort, parent_id,
    path, icon, component, component_name,
    status, visible, keep_alive, always_show,
    creator, create_time, updater, update_time, deleted
)
SELECT '活动发布修改', 'fabaosi:activity:update', 3, 3, @activity_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @activity_menu_id AND permission = 'fabaosi:activity:update'
);

INSERT INTO system_menu (
    name, permission, type, sort, parent_id,
    path, icon, component, component_name,
    status, visible, keep_alive, always_show,
    creator, create_time, updater, update_time, deleted
)
SELECT '活动发布删除', 'fabaosi:activity:delete', 3, 4, @activity_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @activity_menu_id AND permission = 'fabaosi:activity:delete'
);

INSERT INTO system_menu (
    name, permission, type, sort, parent_id,
    path, icon, component, component_name,
    status, visible, keep_alive, always_show,
    creator, create_time, updater, update_time, deleted
)
SELECT '活动发布导出', 'fabaosi:activity:export', 3, 5, @activity_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @activity_menu_id AND permission = 'fabaosi:activity:export'
);

-- 给已经拥有“活动发布”页面菜单的角色补齐按钮权限
INSERT INTO system_role_menu (
    role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id
)
SELECT DISTINCT rm.role_id, btn.id, 'admin', NOW(), 'admin', NOW(), b'0', rm.tenant_id
FROM system_role_menu rm
JOIN system_menu btn ON btn.parent_id = @activity_menu_id
WHERE rm.deleted = b'0'
  AND rm.menu_id = @activity_menu_id
  AND btn.deleted = b'0'
  AND btn.type = 3
  AND NOT EXISTS (
      SELECT 1
      FROM system_role_menu existed
      WHERE existed.deleted = b'0'
        AND existed.role_id = rm.role_id
        AND existed.menu_id = btn.id
        AND existed.tenant_id = rm.tenant_id
  );
