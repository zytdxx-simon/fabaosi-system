-- =============================================
-- 库房业务模块 - 菜单与权限 SQL（幂等版）
-- 不指定id，由AUTO_INCREMENT自动生成，避免主键冲突
-- =============================================

-- ---------------------------
-- 步骤1：查找物资管理目录菜单ID
-- ---------------------------
SET @material_parent_id = (SELECT id FROM `system_menu` WHERE `name` = '物资管理' AND `deleted` = b'0' LIMIT 1);

-- 如果找不到物资管理目录，请手动设置 @material_parent_id
-- SET @material_parent_id = 6130;

SELECT CONCAT('物资管理菜单ID: ', @material_parent_id) AS info;

-- ---------------------------
-- 步骤2：插入「库房业务」页面菜单 (type=2)
-- ---------------------------
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '库房业务', '', 2, 60, @material_parent_id, 'warehouse-asset', 'ep:coin', 'fabaosi/warehouseAsset/index', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (
    SELECT 1 FROM `system_menu` WHERE `name` = '库房业务' AND `parent_id` = @material_parent_id AND `deleted` = b'0'
);

-- ---------------------------
-- 步骤3：获取新插入的库房业务菜单ID
-- ---------------------------
SET @warehouse_asset_menu_id = (SELECT id FROM `system_menu` WHERE `name` = '库房业务' AND `parent_id` = @material_parent_id AND `deleted` = b'0' LIMIT 1);

SELECT CONCAT('库房业务菜单ID: ', @warehouse_asset_menu_id) AS info;

-- ---------------------------
-- 步骤4：插入按钮权限 (type=3)
-- ---------------------------
-- 先清理可能已存在的旧记录（幂等处理）
DELETE FROM `system_menu` WHERE `permission` IN (
  'fabaosi:warehouse-asset:query',
  'fabaosi:warehouse-asset:create',
  'fabaosi:warehouse-asset:update',
  'fabaosi:warehouse-asset:delete',
  'fabaosi:warehouse-asset:import',
  'fabaosi:warehouse-asset:change',
  'fabaosi:warehouse-asset:change-history'
) AND `type` = 3 AND `deleted` = b'0';

-- 插入按钮权限
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
('库房资产查询', 'fabaosi:warehouse-asset:query', 3, 1, @warehouse_asset_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('库房资产新增', 'fabaosi:warehouse-asset:create', 3, 2, @warehouse_asset_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('库房资产修改', 'fabaosi:warehouse-asset:update', 3, 3, @warehouse_asset_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('库房资产删除', 'fabaosi:warehouse-asset:delete', 3, 4, @warehouse_asset_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('库房资产导入', 'fabaosi:warehouse-asset:import', 3, 5, @warehouse_asset_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('库房资产变更', 'fabaosi:warehouse-asset:change', 3, 6, @warehouse_asset_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('库房资产变更历史', 'fabaosi:warehouse-asset:change-history', 3, 7, @warehouse_asset_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ---------------------------
-- 步骤5：为 super_admin 角色分配所有库房业务权限
-- ---------------------------
SET @super_admin_role_id = (SELECT id FROM `system_role` WHERE `code` = 'super_admin' COLLATE utf8mb4_unicode_ci AND `deleted` = b'0' LIMIT 1);

SELECT CONCAT('super_admin角色ID: ', @super_admin_role_id) AS info;

-- 插入角色-菜单关联（幂等）
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT @super_admin_role_id, m.id, 'admin', NOW(), 'admin', NOW(), b'0', 1
FROM `system_menu` m
WHERE m.permission IN (
  'fabaosi:warehouse-asset:query',
  'fabaosi:warehouse-asset:create',
  'fabaosi:warehouse-asset:update',
  'fabaosi:warehouse-asset:delete',
  'fabaosi:warehouse-asset:import',
  'fabaosi:warehouse-asset:change',
  'fabaosi:warehouse-asset:change-history'
) AND m.`deleted` = b'0'
AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = @super_admin_role_id
    AND rm.`menu_id` = m.id
    AND rm.`deleted` = b'0'
);

-- 同时为库房业务页面菜单本身也赋权
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT @super_admin_role_id, @warehouse_asset_menu_id, 'admin', NOW(), 'admin', NOW(), b'0', 1
WHERE NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = @super_admin_role_id
    AND rm.`menu_id` = @warehouse_asset_menu_id
    AND rm.`deleted` = b'0'
);

-- ---------------------------
-- 步骤6：验证结果
-- ---------------------------
SELECT '--- 库房业务菜单及按钮权限 ---' AS info;
SELECT id, name, permission, type, sort, parent_id
FROM `system_menu`
WHERE (`name` = '库房业务' OR `permission` LIKE 'fabaosi:warehouse-asset:%')
AND `deleted` = b'0'
ORDER BY id;

SELECT '--- super_admin 库房业务权限统计 ---' AS info;
SELECT COUNT(*) AS assigned_count
FROM `system_role_menu` rm
JOIN `system_menu` m ON rm.menu_id = m.id
WHERE rm.role_id = @super_admin_role_id
AND rm.deleted = b'0'
AND (m.name = '库房业务' OR m.permission LIKE 'fabaosi:warehouse-asset:%');
