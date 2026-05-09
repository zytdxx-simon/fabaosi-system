-- ============================================
-- 公众号菜单地址权限诊断与修复脚本
-- 当前项目菜单树基于“活动管理”(id = 5986)
-- 执行完成后，请退出后台重新登录
-- ============================================

SET @parent_menu_id = 5986;
SET @menu_path = 'wechat-link';
SET @menu_permission_query = 'fabaosi:wechat-link:query';
SET @menu_permission_create = 'fabaosi:wechat-link:create';
SET @menu_permission_update = 'fabaosi:wechat-link:update';
SET @menu_permission_delete = 'fabaosi:wechat-link:delete';
SET @menu_permission_export = 'fabaosi:wechat-link:export';

SELECT id INTO @admin_role_id
FROM system_role
WHERE deleted = b'0'
  AND code IN ('super_admin', 'super-admin', 'admin')
ORDER BY CASE
    WHEN code = 'super_admin' THEN 0
    WHEN code = 'super-admin' THEN 1
    ELSE 2
END, id
LIMIT 1;

SELECT id INTO @wechat_link_menu_id
FROM system_menu
WHERE deleted = b'0'
  AND parent_id = @parent_menu_id
  AND path = @menu_path
ORDER BY id DESC
LIMIT 1;

-- ============================================
-- 一、诊断
-- ============================================

SELECT '=== 1. 顶级目录检查（活动管理） ===' AS info;
SELECT id, name, type, path, component, status, visible, deleted
FROM system_menu
WHERE id = @parent_menu_id;

SELECT '=== 2. 菜单检查（公众号菜单地址） ===' AS info;
SELECT id, name, type, parent_id, path, icon, component, component_name, status, visible, deleted
FROM system_menu
WHERE deleted = b'0'
  AND parent_id = @parent_menu_id
  AND path = @menu_path;

SELECT '=== 3. 按钮权限检查 ===' AS info;
SELECT id, name, permission, type, sort, parent_id, deleted
FROM system_menu
WHERE deleted = b'0'
  AND parent_id = @wechat_link_menu_id
ORDER BY sort, id;

SELECT '=== 4. 超级管理员角色检查 ===' AS info;
SELECT id, name, code, status, deleted
FROM system_role
WHERE id = @admin_role_id;

SELECT '=== 5. 超级管理员角色菜单授权检查 ===' AS info;
SELECT rm.role_id, rm.menu_id, m.name, m.permission, m.type, rm.tenant_id, rm.deleted
FROM system_role_menu rm
LEFT JOIN system_menu m ON rm.menu_id = m.id
WHERE rm.role_id = @admin_role_id
  AND rm.deleted = b'0'
  AND (
      rm.menu_id = @wechat_link_menu_id
      OR rm.menu_id IN (
          SELECT id FROM system_menu
          WHERE deleted = b'0' AND parent_id = @wechat_link_menu_id
      )
  )
ORDER BY m.type, m.sort, m.id;

SELECT '=== 6. 前端按钮使用的权限标识 ===' AS info;
SELECT @menu_permission_query AS query_perm,
       @menu_permission_create AS create_perm,
       @menu_permission_update AS update_perm,
       @menu_permission_delete AS delete_perm,
       @menu_permission_export AS export_perm;

-- ============================================
-- 二、修复
-- ============================================

-- 1. 创建菜单
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, path, icon, component, component_name,
    status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted
)
SELECT
    '公众号菜单地址', '',
    2, 12, @parent_menu_id, @menu_path, 'ep:link', 'fabaosi/wechatlink/index', 'FabaosiWechatLink',
    0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1
    FROM system_menu
    WHERE deleted = b'0'
      AND parent_id = @parent_menu_id
      AND path = @menu_path
);

SELECT id INTO @wechat_link_menu_id
FROM system_menu
WHERE deleted = b'0'
  AND parent_id = @parent_menu_id
  AND path = @menu_path
ORDER BY id DESC
LIMIT 1;

-- 2. 创建按钮权限
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, path, icon, component, component_name,
    status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted
)
SELECT '公众号链接查询', @menu_permission_query, 3, 1, @wechat_link_menu_id, '', '', '', NULL,
       0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu
    WHERE deleted = b'0' AND parent_id = @wechat_link_menu_id AND permission = @menu_permission_query
);

INSERT INTO system_menu (
    name, permission, type, sort, parent_id, path, icon, component, component_name,
    status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted
)
SELECT '公众号链接新增', @menu_permission_create, 3, 2, @wechat_link_menu_id, '', '', '', NULL,
       0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu
    WHERE deleted = b'0' AND parent_id = @wechat_link_menu_id AND permission = @menu_permission_create
);

INSERT INTO system_menu (
    name, permission, type, sort, parent_id, path, icon, component, component_name,
    status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted
)
SELECT '公众号链接修改', @menu_permission_update, 3, 3, @wechat_link_menu_id, '', '', '', NULL,
       0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu
    WHERE deleted = b'0' AND parent_id = @wechat_link_menu_id AND permission = @menu_permission_update
);

INSERT INTO system_menu (
    name, permission, type, sort, parent_id, path, icon, component, component_name,
    status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted
)
SELECT '公众号链接删除', @menu_permission_delete, 3, 4, @wechat_link_menu_id, '', '', '', NULL,
       0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu
    WHERE deleted = b'0' AND parent_id = @wechat_link_menu_id AND permission = @menu_permission_delete
);

INSERT INTO system_menu (
    name, permission, type, sort, parent_id, path, icon, component, component_name,
    status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted
)
SELECT '公众号链接导出', @menu_permission_export, 3, 5, @wechat_link_menu_id, '', '', '', NULL,
       0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu
    WHERE deleted = b'0' AND parent_id = @wechat_link_menu_id AND permission = @menu_permission_export
);

-- 3. 给超级管理员角色补菜单与按钮授权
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
  AND (m.id = @wechat_link_menu_id OR m.parent_id = @wechat_link_menu_id)
  AND NOT EXISTS (
      SELECT 1
      FROM system_role_menu rm
      WHERE rm.role_id = @admin_role_id
        AND rm.menu_id = m.id
        AND rm.deleted = b'0'
  );

-- ============================================
-- 三、验证
-- ============================================

SELECT '=== 修复后菜单与授权结果 ===' AS info;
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
    CASE WHEN rm.role_id IS NOT NULL THEN '已授权' ELSE '未授权' END AS auth_status
FROM system_menu m
LEFT JOIN system_role_menu rm
    ON rm.menu_id = m.id
   AND rm.role_id = @admin_role_id
   AND rm.deleted = b'0'
WHERE m.deleted = b'0'
  AND (m.id = @wechat_link_menu_id OR m.parent_id = @wechat_link_menu_id)
ORDER BY m.type, m.sort, m.id;
