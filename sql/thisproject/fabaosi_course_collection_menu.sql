-- ----------------------------
-- 课程合集菜单权限配置
-- 父菜单：学修管理
-- ----------------------------

-- 动态获取"学修管理"菜单ID
SET @training_menu_id = (SELECT id FROM system_menu WHERE name = '学修管理' AND deleted = b'0' LIMIT 1);

-- 验证父菜单是否存在
SELECT IF(@training_menu_id IS NULL, 'ERROR: 学修管理菜单不存在', CONCAT('OK: 学修管理菜单ID=', @training_menu_id)) AS result;

-- ----------------------------
-- 1. 创建课程合集页面菜单
-- ----------------------------
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, 
    path, icon, component, status, component_name,
    visible, keep_alive, always_show, 
    creator, create_time, updater, update_time, deleted
)
SELECT '课程合集', '', 2, 20, @training_menu_id,
       'course-collection', 'ep:folder', 'fabaosi/course-collection/index', 0, 'FabaosiCourseCollection',
       b'1', b'1', b'0',
       'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE name = '课程合集' AND parent_id = @training_menu_id AND deleted = b'0'
);

-- 获取课程合集菜单ID
SET @collection_menu_id = (SELECT id FROM system_menu WHERE name = '课程合集' AND parent_id = @training_menu_id AND deleted = b'0' LIMIT 1);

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
SELECT '课程合集查询', 'fabaosi:course-collection:query', 3, 1, @collection_menu_id,
       '', '', '', 0, '',
       b'1', b'1', b'0',
       'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE permission = 'fabaosi:course-collection:query' AND deleted = b'0'
);

-- 新增按钮
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, 
    path, icon, component, status, component_name,
    visible, keep_alive, always_show, 
    creator, create_time, updater, update_time, deleted
)
SELECT '课程合集新增', 'fabaosi:course-collection:create', 3, 2, @collection_menu_id,
       '', '', '', 0, '',
       b'1', b'1', b'0',
       'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE permission = 'fabaosi:course-collection:create' AND deleted = b'0'
);

-- 修改按钮
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, 
    path, icon, component, status, component_name,
    visible, keep_alive, always_show, 
    creator, create_time, updater, update_time, deleted
)
SELECT '课程合集修改', 'fabaosi:course-collection:update', 3, 3, @collection_menu_id,
       '', '', '', 0, '',
       b'1', b'1', b'0',
       'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE permission = 'fabaosi:course-collection:update' AND deleted = b'0'
);

-- 删除按钮
INSERT INTO system_menu (
    name, permission, type, sort, parent_id, 
    path, icon, component, status, component_name,
    visible, keep_alive, always_show, 
    creator, create_time, updater, update_time, deleted
)
SELECT '课程合集删除', 'fabaosi:course-collection:delete', 3, 4, @collection_menu_id,
       '', '', '', 0, '',
       b'1', b'1', b'0',
       'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE permission = 'fabaosi:course-collection:delete' AND deleted = b'0'
);

-- ----------------------------
-- 3. 授权给超级管理员角色
-- ----------------------------
SET @super_admin_role_id = (SELECT id FROM system_role WHERE code = 'super_admin' AND deleted = b'0' LIMIT 1);

-- 授权页面菜单
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, tenant_id)
SELECT @super_admin_role_id, @collection_menu_id, 'admin', NOW(), 'admin', NOW(), 1
WHERE @collection_menu_id IS NOT NULL 
  AND NOT EXISTS (
      SELECT 1 FROM system_role_menu WHERE role_id = @super_admin_role_id AND menu_id = @collection_menu_id
  );

-- 授权按钮权限
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, tenant_id)
SELECT @super_admin_role_id, id, 'admin', NOW(), 'admin', NOW(), 1
FROM system_menu 
WHERE parent_id = @collection_menu_id 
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
WHERE (id = @collection_menu_id OR parent_id = @collection_menu_id) AND deleted = b'0'
ORDER BY type, sort;

SELECT '课程合集菜单权限配置完成！请退出后台重新登录以刷新权限缓存。' AS message;
