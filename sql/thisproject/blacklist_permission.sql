-- ============================================
-- 黑名单管理权限配置脚本
-- 执行完成后，请退出后台重新登录
-- ============================================

-- 查找"活动管理"菜单的ID
SET @parent_menu_id = (
    SELECT id FROM system_menu
    WHERE deleted = b'0'
      AND name = '活动管理' COLLATE utf8mb4_unicode_ci
    ORDER BY id DESC
    LIMIT 1
);

-- 权限标识
SET @menu_path = 'blacklist';
SET @menu_permission_query = 'fabaosi:blacklist:query';
SET @menu_permission_create = 'fabaosi:blacklist:create';
SET @menu_permission_update = 'fabaosi:blacklist:update';
SET @menu_permission_delete = 'fabaosi:blacklist:delete';

-- 查找超级管理员角色ID
SELECT id INTO @admin_role_id
FROM system_role
WHERE deleted = b'0'
  AND code IN ('super_admin' COLLATE utf8mb4_unicode_ci, 'super-admin' COLLATE utf8mb4_unicode_ci, 'admin' COLLATE utf8mb4_unicode_ci)
ORDER BY CASE
    WHEN code = 'super_admin' COLLATE utf8mb4_unicode_ci THEN 0
    WHEN code = 'super-admin' COLLATE utf8mb4_unicode_ci THEN 1
    ELSE 2
END, id
LIMIT 1;

-- ============================================
-- 一、创建菜单
-- ============================================

-- 创建"黑名单管理"菜单（type=2表示菜单）
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, path, icon, component, component_name,
    status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted
)
SELECT
    '黑名单管理', '',
    2, 13, @parent_menu_id, @menu_path, 'ep:warning-filled', 'fabaosi/activity/BlacklistDialog', '',
    0, b'0', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1
    FROM system_menu
    WHERE deleted = b'0'
      AND parent_id = @parent_menu_id
      AND name = '黑名单管理' COLLATE utf8mb4_unicode_ci
);

-- 获取刚创建的菜单ID
SELECT id INTO @blacklist_menu_id
FROM system_menu
WHERE deleted = b'0'
  AND parent_id = @parent_menu_id
  AND name = '黑名单管理' COLLATE utf8mb4_unicode_ci
ORDER BY id DESC
LIMIT 1;

-- ============================================
-- 二、创建按钮权限
-- ============================================

-- 查询权限
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, path, icon, component, component_name,
    status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted
)
SELECT '黑名单查询', @menu_permission_query, 3, 1, @blacklist_menu_id, '', '', '', NULL,
       0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu
    WHERE deleted = b'0' AND parent_id = @blacklist_menu_id AND permission = @menu_permission_query COLLATE utf8mb4_unicode_ci
);

-- 创建权限
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, path, icon, component, component_name,
    status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted
)
SELECT '黑名单新增', @menu_permission_create, 3, 2, @blacklist_menu_id, '', '', '', NULL,
       0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu
    WHERE deleted = b'0' AND parent_id = @blacklist_menu_id AND permission = @menu_permission_create COLLATE utf8mb4_unicode_ci
);

-- 删除权限
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, path, icon, component, component_name,
    status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted
)
SELECT '黑名单删除', @menu_permission_delete, 3, 3, @blacklist_menu_id, '', '', '', NULL,
       0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu
    WHERE deleted = b'0' AND parent_id = @blacklist_menu_id AND permission = @menu_permission_delete COLLATE utf8mb4_unicode_ci
);

-- 编辑权限
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, path, icon, component, component_name,
    status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted
)
SELECT '黑名单编辑', @menu_permission_update, 3, 4, @blacklist_menu_id, '', '', '', NULL,
       0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu
    WHERE deleted = b'0' AND parent_id = @blacklist_menu_id AND permission = @menu_permission_update COLLATE utf8mb4_unicode_ci
);

-- ============================================
-- 三、给超级管理员角色授权
-- ============================================

INSERT INTO system_role_menu (
    role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id
)
SELECT
    r.id,
    m.id,
    'admin',
    NOW(),
    'admin',
    NOW(),
    b'0',
    r.tenant_id
FROM system_menu m
INNER JOIN system_role r ON r.id = @admin_role_id
WHERE m.deleted = b'0'
  AND (m.id = @blacklist_menu_id OR m.parent_id = @blacklist_menu_id)
  AND NOT EXISTS (
      SELECT 1
      FROM system_role_menu rm
      WHERE rm.role_id = @admin_role_id
        AND rm.menu_id = m.id
        AND rm.deleted = b'0'
  );

-- ============================================
-- 四、验证结果
-- ============================================

SELECT '=== 黑名单管理菜单与权限配置结果 ===' AS info;

SELECT
    m.id,
    m.name,
    m.permission,
    CASE m.type
        WHEN 1 THEN '目录'
        WHEN 2 THEN '菜单'
        WHEN 3 THEN '按钮'
    END AS type_name,
    m.parent_id,
    m.path,
    m.component,
    m.sort,
    CASE WHEN rm.role_id IS NOT NULL THEN '已授权' ELSE '未授权' END AS auth_status
FROM system_menu m
LEFT JOIN system_role_menu rm
    ON rm.menu_id = m.id
   AND rm.role_id = @admin_role_id
   AND rm.deleted = b'0'
WHERE m.deleted = b'0'
  AND (m.id = @blacklist_menu_id OR m.parent_id = @blacklist_menu_id)
ORDER BY m.type, m.sort, m.id;

SELECT '=== 执行完成！请退出后台重新登录 ===' AS info;
