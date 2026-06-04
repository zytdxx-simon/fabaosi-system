-- ----------------------------
-- 课程管理菜单权限配置
-- ----------------------------

-- 获取父菜单ID(活动管理目录，ID=5986)
SET @parent_menu_id = 5986;

-- 验证父菜单是否存在
SELECT IF(@parent_menu_id IS NULL, 'ERROR: 活动管理菜单不存在', 'OK: 找到活动管理菜单') AS result;

-- ----------------------------
-- 1. 创建课程管理菜单
-- ----------------------------
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, 
    path, icon, component, status, component_name,
    visible, keep_alive, always_show, 
    creator, create_time, updater, update_time, deleted
)
SELECT '课程管理', '', 2, 11, @parent_menu_id,
       'course', 'ep:document', 'fabaosi/course/index', 0, 'FabaosiCourse',
       b'1', b'1', b'0',
       'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE name = '课程管理' AND parent_id = @parent_menu_id AND deleted = b'0'
);

-- 获取刚创建的菜单ID
SET @menu_id = (SELECT id FROM system_menu WHERE name = '课程管理' AND parent_id = @parent_menu_id AND deleted = b'0' LIMIT 1);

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
SELECT '课程管理查询', 'fabaosi:course:query', 3, 1, @menu_id,
       '', '', '', 0, '',
       b'1', b'1', b'0',
       'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE permission = 'fabaosi:course:query' AND deleted = b'0'
);

-- 新增按钮
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, 
    path, icon, component, status, component_name,
    visible, keep_alive, always_show, 
    creator, create_time, updater, update_time, deleted
)
SELECT '课程管理新增', 'fabaosi:course:create', 3, 2, @menu_id,
       '', '', '', 0, '',
       b'1', b'1', b'0',
       'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE permission = 'fabaosi:course:create' AND deleted = b'0'
);

-- 修改按钮
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, 
    path, icon, component, status, component_name,
    visible, keep_alive, always_show, 
    creator, create_time, updater, update_time, deleted
)
SELECT '课程管理修改', 'fabaosi:course:update', 3, 3, @menu_id,
       '', '', '', 0, '',
       b'1', b'1', b'0',
       'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE permission = 'fabaosi:course:update' AND deleted = b'0'
);

-- 删除按钮
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, 
    path, icon, component, status, component_name,
    visible, keep_alive, always_show, 
    creator, create_time, updater, update_time, deleted
)
SELECT '课程管理删除', 'fabaosi:course:delete', 3, 4, @menu_id,
       '', '', '', 0, '',
       b'1', b'1', b'0',
       'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE permission = 'fabaosi:course:delete' AND deleted = b'0'
);

-- ----------------------------
-- 3. 授权给超级管理员角色
-- ----------------------------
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
SELECT id, name, permission, type, sort, parent_id, path, component 
FROM system_menu 
WHERE (id = @menu_id OR parent_id = @menu_id) AND deleted = b'0'
ORDER BY type, sort;

SELECT '课程管理菜单权限配置完成！请退出后台重新登录以刷新权限缓存。' AS message;
