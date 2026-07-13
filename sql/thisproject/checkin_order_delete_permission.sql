-- ============================================================
-- 入住管理 - 新增删除权限按钮
-- ============================================================

-- 1. 获取"入住管理"菜单ID
SET @ci_menu = (SELECT id FROM `system_menu` WHERE `name` = '入住管理' AND `path` = 'checkin-management' AND `deleted` = 0 LIMIT 1);

-- 2. 插入删除权限按钮
INSERT INTO `system_menu`(`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('入住管理-删除', 'fabaosi:checkin-order:delete', 3, 5, @ci_menu, '', '', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 3. 给 super_admin 角色分配删除权限
INSERT INTO `system_role_menu`(`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT r.id, m.id, '1', NOW(), '1', NOW(), b'0'
FROM `system_role` r
CROSS JOIN `system_menu` m
WHERE r.`code` = 'super_admin'
  AND m.`name` = '入住管理-删除'
  AND m.`parent_id` = @ci_menu
  AND m.`deleted` = 0
  AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = r.`id` AND rm.`menu_id` = m.`id` AND rm.`deleted` = 0
  );
