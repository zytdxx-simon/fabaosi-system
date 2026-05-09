-- 公众号菜单地址菜单与按钮权限初始化
-- 适用于当前库已经存在“活动管理”(id = 5986) 顶级目录的情况
-- 执行后，还需要重新登录后台，刷新前端权限缓存

SET @parent_menu_id = 5986;
SET @menu_path = 'wechat-link';
SET @menu_component = 'fabaosi/wechatlink/index';
SET @menu_component_name = 'FabaosiWechatLink';

-- 1. 创建菜单（挂到“活动管理”目录下）
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, path, icon, component, component_name,
    status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted
)
SELECT
    '公众号菜单地址', '',
    2, 12, @parent_menu_id, @menu_path, 'ep:link', @menu_component, @menu_component_name,
    0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1
    FROM system_menu
    WHERE deleted = b'0'
      AND parent_id = @parent_menu_id
      AND path = @menu_path
);

-- 2. 获取菜单 ID
SELECT id INTO @wechat_link_menu_id
FROM system_menu
WHERE deleted = b'0'
  AND parent_id = @parent_menu_id
  AND path = @menu_path
ORDER BY id DESC
LIMIT 1;

-- 3. 创建按钮权限
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, path, icon, component, component_name,
    status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted
)
SELECT '公众号链接查询', 'fabaosi:wechat-link:query', 3, 1, @wechat_link_menu_id, '', '', '', NULL,
       0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu
    WHERE deleted = b'0'
      AND parent_id = @wechat_link_menu_id
      AND permission = 'fabaosi:wechat-link:query'
);

INSERT INTO system_menu (
    name, permission, type, sort, parent_id, path, icon, component, component_name,
    status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted
)
SELECT '公众号链接新增', 'fabaosi:wechat-link:create', 3, 2, @wechat_link_menu_id, '', '', '', NULL,
       0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu
    WHERE deleted = b'0'
      AND parent_id = @wechat_link_menu_id
      AND permission = 'fabaosi:wechat-link:create'
);

INSERT INTO system_menu (
    name, permission, type, sort, parent_id, path, icon, component, component_name,
    status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted
)
SELECT '公众号链接修改', 'fabaosi:wechat-link:update', 3, 3, @wechat_link_menu_id, '', '', '', NULL,
       0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu
    WHERE deleted = b'0'
      AND parent_id = @wechat_link_menu_id
      AND permission = 'fabaosi:wechat-link:update'
);

INSERT INTO system_menu (
    name, permission, type, sort, parent_id, path, icon, component, component_name,
    status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted
)
SELECT '公众号链接删除', 'fabaosi:wechat-link:delete', 3, 4, @wechat_link_menu_id, '', '', '', NULL,
       0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu
    WHERE deleted = b'0'
      AND parent_id = @wechat_link_menu_id
      AND permission = 'fabaosi:wechat-link:delete'
);

INSERT INTO system_menu (
    name, permission, type, sort, parent_id, path, icon, component, component_name,
    status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted
)
SELECT '公众号链接导出', 'fabaosi:wechat-link:export', 3, 5, @wechat_link_menu_id, '', '', '', NULL,
       0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu
    WHERE deleted = b'0'
      AND parent_id = @wechat_link_menu_id
      AND permission = 'fabaosi:wechat-link:export'
);

-- 4. 给超级管理员角色补权限
-- 优先匹配 super-admin，兼容 admin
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

-- 5. 验证结果
SELECT
    m.id,
    m.name,
    m.permission,
    m.type,
    m.parent_id
FROM system_menu m
WHERE m.id = @wechat_link_menu_id OR m.parent_id = @wechat_link_menu_id
ORDER BY m.type, m.sort, m.id;
