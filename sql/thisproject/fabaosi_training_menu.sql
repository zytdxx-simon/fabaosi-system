-- ----------------------------
-- 学修管理菜单权限配置
-- ----------------------------

-- 获取父菜单ID(活动管理目录，ID=5986)
SET @parent_menu_id = 5986;

-- 验证父菜单是否存在
SELECT IF(@parent_menu_id IS NULL, 'ERROR: 活动管理菜单不存在', 'OK: 找到活动管理菜单') AS result;

-- ----------------------------
-- 1. 创建学修管理菜单
-- ----------------------------
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, 
    path, icon, component, status, component_name,
    visible, keep_alive, always_show, 
    creator, create_time, updater, update_time, deleted
)
SELECT '学修管理', '', 2, 10, @parent_menu_id,
       'training', 'ep:reading', 'fabaosi/training/index', 0, 'FabaosiTraining',
       b'1', b'1', b'0',
       'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE name = '学修管理' AND parent_id = @parent_menu_id AND deleted = b'0'
);

-- 获取刚创建的菜单ID
SET @menu_id = (SELECT id FROM system_menu WHERE name = '学修管理' AND parent_id = @parent_menu_id AND deleted = b'0' LIMIT 1);

-- ----------------------------
-- 2. 创建按钮权限
-- ----------------------------

-- 查询按钮
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, 
    path, icon, component, status, component_name,
    visible, keep_alive, always_show, 
    creator, create_time, updater, update_time, deleted
)
SELECT '学修管理查询', 'fabaosi:training:query', 3, 1, @menu_id,
       '', '', '', 0, '',
       b'1', b'1', b'0',
       'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE permission = 'fabaosi:training:query' AND deleted = b'0'
);

-- 新增按钮
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, 
    path, icon, component, status, component_name,
    visible, keep_alive, always_show, 
    creator, create_time, updater, update_time, deleted
)
SELECT '学修管理新增', 'fabaosi:training:create', 3, 2, @menu_id,
       '', '', '', 0, '',
       b'1', b'1', b'0',
       'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE permission = 'fabaosi:training:create' AND deleted = b'0'
);

-- 修改按钮
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, 
    path, icon, component, status, component_name,
    visible, keep_alive, always_show, 
    creator, create_time, updater, update_time, deleted
)
SELECT '学修管理修改', 'fabaosi:training:update', 3, 3, @menu_id,
       '', '', '', 0, '',
       b'1', b'1', b'0',
       'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE permission = 'fabaosi:training:update' AND deleted = b'0'
);

-- 删除按钮
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, 
    path, icon, component, status, component_name,
    visible, keep_alive, always_show, 
    creator, create_time, updater, update_time, deleted
)
SELECT '学修管理删除', 'fabaosi:training:delete', 3, 4, @menu_id,
       '', '', '', 0, '',
       b'1', b'1', b'0',
       'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE permission = 'fabaosi:training:delete' AND deleted = b'0'
);

-- ----------------------------
-- 3. 授权给超级管理员角色
-- ----------------------------
-- 获取超级管理员角色ID
SET @super_admin_role_id = (SELECT id FROM system_role WHERE code = 'super_admin' AND deleted = b'0' LIMIT 1);

-- 授权菜单
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, tenant_id)
SELECT @super_admin_role_id, @menu_id, 'admin', NOW(), 'admin', NOW(), 1
WHERE @menu_id IS NOT NULL 
  AND NOT EXISTS (
      SELECT 1 FROM system_role_menu WHERE role_id = @super_admin_role_id AND menu_id = @menu_id
  );

-- 授权按钮权限
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, tenant_id)
SELECT @super_admin_role_id, id, 'admin', NOW(), 'admin', NOW(), 1
FROM system_menu 
WHERE parent_id = @menu_id 
  AND type = 3 
  AND deleted = b'0'
  AND NOT EXISTS (
      SELECT 1 FROM system_role_menu WHERE role_id = @super_admin_role_id AND menu_id = system_menu.id
  );

-- ----------------------------
-- 4. 验证结果
-- ----------------------------
-- 查看创建的菜单
SELECT id, name, permission, type, sort, parent_id, path, component 
FROM system_menu 
WHERE (id = @menu_id OR parent_id = @menu_id) AND deleted = b'0'
ORDER BY type, sort;

-- 查看授权情况
SELECT 
    rm.role_id,
    r.name AS role_name,
    rm.menu_id,
    m.name AS menu_name,
    m.permission
FROM system_role_menu rm
INNER JOIN system_role r ON rm.role_id = r.id
INNER JOIN system_menu m ON rm.menu_id = m.id
WHERE rm.role_id = @super_admin_role_id
  AND (m.id = @menu_id OR m.parent_id = @menu_id)
  AND r.deleted = b'0'
  AND m.deleted = b'0'
ORDER BY m.type, m.sort;

SELECT '学修管理菜单权限配置完成！请退出后台重新登录以刷新权限缓存。' AS message;
