-- ============================================================
-- 房间业务管理 - 菜单与权限初始化
-- 将新菜单添加到已有的"住宿管理"目录下
-- 执行前请确保"住宿管理"顶级菜单已存在
-- ============================================================

-- 1. 获取"住宿管理"父菜单ID
SET @parent_id = (SELECT id FROM `system_menu` WHERE `name` = '住宿管理' AND `parent_id` = 0 AND `deleted` = 0 LIMIT 1);

-- 2. 创建子菜单：房间业务管理
INSERT INTO `system_menu`(`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('房间业务管理', 'fabaosi:accommodation:room-business:query', 2, 5, @parent_id, 'room-business', 'ep:calendar', 'fabaosi/accommodation/RoomBusiness', 'RoomBusiness', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

SET @rb_menu = LAST_INSERT_ID();

-- 3. 按钮权限
INSERT INTO `system_menu`(`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('房间业务-查询', 'fabaosi:accommodation:room-business:query', 3, 1, @rb_menu, '', '', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('房间业务-操作', 'fabaosi:accommodation:room-business:operate', 3, 2, @rb_menu, '', '', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 4. 给 super_admin 角色分配权限
INSERT INTO `system_role_menu`(`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT r.id, m.id, '1', NOW(), '1', NOW(), b'0'
FROM `system_role` r
CROSS JOIN `system_menu` m
WHERE r.`code` = 'super_admin'
  AND m.`id` IN (@rb_menu)
  AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = r.`id` AND rm.`menu_id` = m.`id` AND rm.`deleted` = 0
  );

-- 也分配按钮权限
INSERT INTO `system_role_menu`(`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT r.id, m.id, '1', NOW(), '1', NOW(), b'0'
FROM `system_role` r
CROSS JOIN `system_menu` m
WHERE r.`code` = 'super_admin'
  AND m.`parent_id` = @rb_menu
  AND m.`deleted` = 0
  AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = r.`id` AND rm.`menu_id` = m.`id` AND rm.`deleted` = 0
  );
