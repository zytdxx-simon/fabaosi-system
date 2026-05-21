-- 查找"佛事管理"目录ID（需提前在菜单管理中创建）
SET @buddhism_catalog_id := (
    SELECT id FROM system_menu
    WHERE deleted = b'0' AND parent_id = 0 AND name = '佛事管理'
    LIMIT 1
);

SET @buddhism_menu_id := (
    SELECT id FROM system_menu
    WHERE deleted = b'0' AND type = 2
      AND (component = 'fabaosi/buddhism/index' OR permission = 'fabaosi:buddhism:query')
    LIMIT 1
);

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '佛事发布', 'fabaosi:buddhism:query', 2, 1, @buddhism_catalog_id, 'buddhism', 'ep:place', 'fabaosi/buddhism/index', 'FabaosiBuddhism', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE @buddhism_menu_id IS NULL;

SET @buddhism_menu_id := COALESCE(@buddhism_menu_id, LAST_INSERT_ID());

UPDATE system_menu
SET name = '佛事发布',
    permission = 'fabaosi:buddhism:query',
    component = 'fabaosi/buddhism/index',
    component_name = 'FabaosiBuddhism',
    update_time = NOW()
WHERE id = @buddhism_menu_id;

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '佛事查询', 'fabaosi:buddhism:query', 3, 1, @buddhism_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @buddhism_menu_id AND permission = 'fabaosi:buddhism:query');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '佛事新增', 'fabaosi:buddhism:create', 3, 2, @buddhism_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @buddhism_menu_id AND permission = 'fabaosi:buddhism:create');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '佛事修改', 'fabaosi:buddhism:update', 3, 3, @buddhism_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @buddhism_menu_id AND permission = 'fabaosi:buddhism:update');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '佛事删除', 'fabaosi:buddhism:delete', 3, 4, @buddhism_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @buddhism_menu_id AND permission = 'fabaosi:buddhism:delete');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '佛事导出', 'fabaosi:buddhism:export', 3, 5, @buddhism_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @buddhism_menu_id AND permission = 'fabaosi:buddhism:export');

SET @finance_menu_id := (
    SELECT id FROM system_menu
    WHERE deleted = b'0' AND type = 2
      AND (component = 'fabaosi/finance-info/index' OR permission = 'fabaosi:finance-info:query')
    LIMIT 1
);

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '财务信息', 'fabaosi:finance-info:query', 2, 2, @buddhism_catalog_id, 'finance-info', 'ep:money', 'fabaosi/finance-info/index', 'FabaosiFinanceInfo', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE @finance_menu_id IS NULL;

SET @finance_menu_id := COALESCE(@finance_menu_id, LAST_INSERT_ID());

UPDATE system_menu
SET name = '财务信息',
    permission = 'fabaosi:finance-info:query',
    component = 'fabaosi/finance-info/index',
    component_name = 'FabaosiFinanceInfo',
    update_time = NOW()
WHERE id = @finance_menu_id;

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '财务信息查询', 'fabaosi:finance-info:query', 3, 1, @finance_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @finance_menu_id AND permission = 'fabaosi:finance-info:query');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '财务信息新增', 'fabaosi:finance-info:create', 3, 2, @finance_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @finance_menu_id AND permission = 'fabaosi:finance-info:create');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '财务信息修改', 'fabaosi:finance-info:update', 3, 3, @finance_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @finance_menu_id AND permission = 'fabaosi:finance-info:update');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '财务信息删除', 'fabaosi:finance-info:delete', 3, 4, @finance_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @finance_menu_id AND permission = 'fabaosi:finance-info:delete');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '财务信息导出', 'fabaosi:finance-info:export', 3, 5, @finance_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @finance_menu_id AND permission = 'fabaosi:finance-info:export');

-- ==================== 佛事活动菜单 ====================
SET @buddhism_activity_menu_id := (
    SELECT id FROM system_menu
    WHERE deleted = b'0' AND type = 2
      AND (component = 'fabaosi/buddhism-activity/index' OR permission = 'fabaosi:buddhism-activity:query')
    LIMIT 1
);

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '佛事活动', 'fabaosi:buddhism-activity:query', 2, 3, @buddhism_catalog_id, 'buddhism-activity', 'ep:collection', 'fabaosi/buddhism-activity/index', 'FabaosiBuddhismActivity', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE @buddhism_activity_menu_id IS NULL;

SET @buddhism_activity_menu_id := COALESCE(@buddhism_activity_menu_id, LAST_INSERT_ID());

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '佛事活动查询', 'fabaosi:buddhism-activity:query', 3, 1, @buddhism_activity_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @buddhism_activity_menu_id AND permission = 'fabaosi:buddhism-activity:query');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '佛事活动新增', 'fabaosi:buddhism-activity:create', 3, 2, @buddhism_activity_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @buddhism_activity_menu_id AND permission = 'fabaosi:buddhism-activity:create');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '佛事活动修改', 'fabaosi:buddhism-activity:update', 3, 3, @buddhism_activity_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @buddhism_activity_menu_id AND permission = 'fabaosi:buddhism-activity:update');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '佛事活动删除', 'fabaosi:buddhism-activity:delete', 3, 4, @buddhism_activity_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @buddhism_activity_menu_id AND permission = 'fabaosi:buddhism-activity:delete');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '佛事活动导出', 'fabaosi:buddhism-activity:export', 3, 5, @buddhism_activity_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @buddhism_activity_menu_id AND permission = 'fabaosi:buddhism-activity:export');
