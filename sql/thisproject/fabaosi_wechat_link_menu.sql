-- 公众号链接管理 菜单
-- 一级菜单 ID: 使用一个不冲突的ID，这里假设法报寺模块的菜单从 1200 开始

-- 1. 先查找或创建顶级菜单（如果需要的话）
-- 这里假设已经有一个"法报寺管理"的父菜单，如果没有需要手动创建

-- 2. 公众号链接管理 菜单
SET @wechat_link_menu_id = 1205;

-- 插入公众号链接管理菜单
INSERT INTO system_menu (id, name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT @wechat_link_menu_id, '公众号链接', '', 2, 5, 1200, 'wechat-link', 'ep:link', 'fabaosi/wechatlink/index', 'FabaosiWechatLink', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE id = @wechat_link_menu_id AND deleted = b'0');

-- 公众号链接管理 按钮权限
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '公众号链接查询', 'fabaosi:wechat-link:query', 3, 1, @wechat_link_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @wechat_link_menu_id AND permission = 'fabaosi:wechat-link:query');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '公众号链接新增', 'fabaosi:wechat-link:create', 3, 2, @wechat_link_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @wechat_link_menu_id AND permission = 'fabaosi:wechat-link:create');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '公众号链接修改', 'fabaosi:wechat-link:update', 3, 3, @wechat_link_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @wechat_link_menu_id AND permission = 'fabaosi:wechat-link:update');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '公众号链接删除', 'fabaosi:wechat-link:delete', 3, 4, @wechat_link_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @wechat_link_menu_id AND permission = 'fabaosi:wechat-link:delete');

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '公众号链接导出', 'fabaosi:wechat-link:export', 3, 5, @wechat_link_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE deleted = b'0' AND parent_id = @wechat_link_menu_id AND permission = 'fabaosi:wechat-link:export');
