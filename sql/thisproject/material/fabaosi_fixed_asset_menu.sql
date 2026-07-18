-- =============================================
-- 固定资产模块 - 菜单与权限 SQL（幂等版）
-- =============================================

-- ---------------------------
-- 步骤1：查找物资管理目录菜单ID
-- ---------------------------
SET @material_parent_id = (SELECT id FROM `system_menu` WHERE `name` = '物资管理' AND `deleted` = b'0' LIMIT 1);

SELECT CONCAT('物资管理菜单ID: ', @material_parent_id) AS info;

-- ---------------------------
-- 步骤2：插入「固定资产」页面菜单 (type=2)
-- ---------------------------
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '固定资产', '', 2, 70, @material_parent_id, 'fixed-asset', 'ep:office-building', 'fabaosi/fixedAsset/index', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM `system_menu` WHERE `name` = '固定资产' AND `parent_id` = @material_parent_id AND `deleted` = b'0'
);

-- ---------------------------
-- 步骤3：获取新插入的固定资产菜单ID
-- ---------------------------
SET @fixed_asset_menu_id = (SELECT id FROM `system_menu` WHERE `name` = '固定资产' AND `parent_id` = @material_parent_id AND `deleted` = b'0' LIMIT 1);

SELECT CONCAT('固定资产菜单ID: ', @fixed_asset_menu_id) AS info;

-- ---------------------------
-- 步骤4：插入按钮权限 (type=3)
-- ---------------------------
DELETE FROM `system_menu` WHERE `permission` IN (
  'fabaosi:fixed-asset:query',
  'fabaosi:fixed-asset:create',
  'fabaosi:fixed-asset:update',
  'fabaosi:fixed-asset:delete',
  'fabaosi:fixed-asset:import',
  'fabaosi:fixed-asset:change',
  'fabaosi:fixed-asset:change-history'
) AND `type` = 3 AND `deleted` = b'0';

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
('固定资产查询', 'fabaosi:fixed-asset:query', 3, 1, @fixed_asset_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('固定资产新增', 'fabaosi:fixed-asset:create', 3, 2, @fixed_asset_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('固定资产修改', 'fabaosi:fixed-asset:update', 3, 3, @fixed_asset_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('固定资产删除', 'fabaosi:fixed-asset:delete', 3, 4, @fixed_asset_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('固定资产导入', 'fabaosi:fixed-asset:import', 3, 5, @fixed_asset_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('固定资产变更', 'fabaosi:fixed-asset:change', 3, 6, @fixed_asset_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('固定资产变更历史', 'fabaosi:fixed-asset:change-history', 3, 7, @fixed_asset_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ---------------------------
-- 步骤5：为 super_admin 角色分配所有固定资产权限
-- ---------------------------
SET @super_admin_role_id = (SELECT id FROM `system_role` WHERE `code` = 'super_admin' COLLATE utf8mb4_unicode_ci AND `deleted` = b'0' LIMIT 1);

INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT @super_admin_role_id, m.id, 'admin', NOW(), 'admin', NOW(), b'0', 1
FROM `system_menu` m
WHERE m.permission IN (
  'fabaosi:fixed-asset:query', 'fabaosi:fixed-asset:create', 'fabaosi:fixed-asset:update',
  'fabaosi:fixed-asset:delete', 'fabaosi:fixed-asset:import',
  'fabaosi:fixed-asset:change', 'fabaosi:fixed-asset:change-history'
) AND m.`deleted` = b'0'
AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm WHERE rm.`role_id` = @super_admin_role_id AND rm.`menu_id` = m.id AND rm.`deleted` = b'0'
);

INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT @super_admin_role_id, @fixed_asset_menu_id, 'admin', NOW(), 'admin', NOW(), b'0', 1
WHERE NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm WHERE rm.`role_id` = @super_admin_role_id AND rm.`menu_id` = @fixed_asset_menu_id AND rm.`deleted` = b'0'
);

-- ---------------------------
-- 步骤6：验证
-- ---------------------------
SELECT '--- 固定资产菜单及按钮权限 ---' AS info;
SELECT id, name, permission, type, sort, parent_id FROM `system_menu`
WHERE (`name` = '固定资产' OR `permission` LIKE 'fabaosi:fixed-asset:%') AND `deleted` = b'0' ORDER BY id;
