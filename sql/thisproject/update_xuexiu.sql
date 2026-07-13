INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '学修统计', 'fabaosi:training-statistics:query', 2, 3, 6090, 'training-statistics', 'ep:data-line', 'fabaosi/training-statistics/index', 'FabaosiTrainingStatistics',
       0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE name = '学修统计' COLLATE utf8mb4_unicode_ci AND parent_id = 6090 AND type = 2 AND deleted = b'0'
);

SET @ts_menu_id = (SELECT id FROM system_menu WHERE name = '学修统计' COLLATE utf8mb4_unicode_ci AND parent_id = 6090 AND type = 2 AND deleted = b'0' LIMIT 1);

-- 2. 创建按钮权限（查询）
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '学修统计查询', 'fabaosi:training-statistics:query', 3, 1, @ts_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM system_menu WHERE permission = 'fabaosi:training-statistics:query' COLLATE utf8mb4_unicode_ci AND parent_id = @ts_menu_id AND deleted = b'0'
);

-- 3. 授权给 super_admin
SET @super_admin_role_id = (SELECT id FROM system_role WHERE code = 'super_admin' COLLATE utf8mb4_unicode_ci AND deleted = b'0' LIMIT 1);

INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT @super_admin_role_id, m.id, 'admin', NOW(), 'admin', NOW(), b'0', 1
FROM system_menu m
WHERE m.id = @ts_menu_id OR (m.parent_id = @ts_menu_id AND m.deleted = b'0')
  AND NOT EXISTS (
      SELECT 1 FROM system_role_menu rm WHERE rm.role_id = @super_admin_role_id AND rm.menu_id = m.id AND rm.deleted = b'0'
  );

SELECT '学修统计菜单配置完成！' AS info;