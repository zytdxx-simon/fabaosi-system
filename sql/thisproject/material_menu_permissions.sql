-- =============================================
-- 物资管理模块 - 按钮权限补充SQL（幂等版）
-- 不指定id，由AUTO_INCREMENT自动生成，避免主键冲突
-- =============================================

-- 先清理可能已存在的旧记录（幂等处理）
DELETE FROM `system_menu` WHERE `permission` IN (
  'fabaosi:material-category:query', 'fabaosi:material-category:create', 'fabaosi:material-category:update', 'fabaosi:material-category:delete',
  'fabaosi:warehouse:query', 'fabaosi:warehouse:create', 'fabaosi:warehouse:update', 'fabaosi:warehouse:delete',
  'fabaosi:material-inbound:query', 'fabaosi:material-inbound:create', 'fabaosi:material-inbound:update', 'fabaosi:material-inbound:delete',
  'fabaosi:material-outbound:query', 'fabaosi:material-outbound:create', 'fabaosi:material-outbound:update', 'fabaosi:material-outbound:delete',
  'fabaosi:inventory-check:query', 'fabaosi:inventory-check:create', 'fabaosi:inventory-check:update', 'fabaosi:inventory-check:delete',
  'fabaosi:inventory-check:submit', 'fabaosi:inventory-check:audit', 'fabaosi:inventory-check:export',
  'fabaosi:material-info:query'
) AND `type` = 3;

-- ---------------------------
-- 1. 物资分类 (父菜单ID=6131)
-- Controller: MaterialCategoryController
-- ---------------------------
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
('物资分类查询', 'fabaosi:material-category:query', 3, 1, 6131, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('物资分类新增', 'fabaosi:material-category:create', 3, 2, 6131, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('物资分类修改', 'fabaosi:material-category:update', 3, 3, 6131, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('物资分类删除', 'fabaosi:material-category:delete', 3, 4, 6131, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ---------------------------
-- 2. 库房管理 (父菜单ID=6132)
-- Controller: WarehouseController
-- ---------------------------
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
('库房查询', 'fabaosi:warehouse:query', 3, 1, 6132, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('库房新增', 'fabaosi:warehouse:create', 3, 2, 6132, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('库房修改', 'fabaosi:warehouse:update', 3, 3, 6132, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('库房删除', 'fabaosi:warehouse:delete', 3, 4, 6132, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ---------------------------
-- 3. 物资入库 (父菜单ID=6133)
-- Controller: MaterialInboundController
-- ---------------------------
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
('物资入库查询', 'fabaosi:material-inbound:query', 3, 1, 6133, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('物资入库新增', 'fabaosi:material-inbound:create', 3, 2, 6133, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('物资入库修改', 'fabaosi:material-inbound:update', 3, 3, 6133, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('物资入库删除', 'fabaosi:material-inbound:delete', 3, 4, 6133, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ---------------------------
-- 4. 出库管理 (父菜单ID=6134)
-- Controller: MaterialOutboundController
-- ---------------------------
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
('物资出库查询', 'fabaosi:material-outbound:query', 3, 1, 6134, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('物资出库新增', 'fabaosi:material-outbound:create', 3, 2, 6134, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('物资出库修改', 'fabaosi:material-outbound:update', 3, 3, 6134, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('物资出库删除', 'fabaosi:material-outbound:delete', 3, 4, 6134, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ---------------------------
-- 5. 仓库盘点 (父菜单ID=6135)
-- Controller: InventoryCheckController
-- ---------------------------
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
('仓库盘点查询', 'fabaosi:inventory-check:query', 3, 1, 6135, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('仓库盘点新增', 'fabaosi:inventory-check:create', 3, 2, 6135, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('仓库盘点修改', 'fabaosi:inventory-check:update', 3, 3, 6135, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('仓库盘点删除', 'fabaosi:inventory-check:delete', 3, 4, 6135, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('仓库盘点提交', 'fabaosi:inventory-check:submit', 3, 5, 6135, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('仓库盘点审核', 'fabaosi:inventory-check:audit', 3, 6, 6135, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('仓库盘点导出', 'fabaosi:inventory-check:export', 3, 7, 6135, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ---------------------------
-- 6. 物资信息 (辅助API，父菜单ID=6131 挂在物资分类下)
-- Controller: MaterialInfoController (被入库、出库等页面调用)
-- ---------------------------
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
('物资信息查询', 'fabaosi:material-info:query', 3, 5, 6131, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- =============================================
-- 执行完毕后，请记得在管理后台给新角色重新分配
-- 「物资管理」目录下的所有菜单和按钮权限
-- =============================================
