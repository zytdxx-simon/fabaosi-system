-- =============================================
-- 库房管理模块 - 菜单与权限 SQL
-- 说明：此脚本用于在数据库中添加"库房管理"菜单
-- 注意：请根据实际的 menu 表和 parentId 调整
-- =============================================

-- 添加菜单"库房管理"（请根据实际 parentId 调整，例如挂到 fabaosi 父菜单下）
-- 组件路径：fabaosi/warehouse/index
-- 路由路径：warehouse
-- 权限标识前缀：fabaosi:warehouse

-- 示例SQL（请根据实际情况调整）：
-- INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, status, tenant_id, creator, updater, create_time, update_time, deleted)
-- VALUES ('库房管理', '', 2, 10, <parent_menu_id>, 'warehouse', 'ep:office-building', 'fabaosi/warehouse/index', 0, 1, 'admin', 'admin', NOW(), NOW(), 0);

-- 对应权限按钮（在菜单管理界面中为"库房管理"添加按钮权限）：
-- fabaosi:warehouse:query   - 库房查询
-- fabaosi:warehouse:create  - 库房新增
-- fabaosi:warehouse:update  - 库房修改
-- fabaosi:warehouse:delete  - 库房删除

-- =============================================
-- 库房类型数据字典
-- =============================================
-- 字典类型：fabaosi_warehouse_type
-- 字典数据：
--   - 原料库
--   - 半成品库
--   - 成品库
--   - 备件库

-- 示例SQL（请根据实际情况调整）：
-- INSERT INTO system_dict_type (name, type, status, remark, creator, create_time, updater, update_time, deleted)
-- VALUES ('库房类型', 'fabaosi_warehouse_type', 0, '库房类型字典', 'admin', NOW(), 'admin', NOW(), 0);

-- INSERT INTO system_dict_data (sort, label, value, dict_type, status, color_type, css_class, remark, creator, create_time, updater, update_time, deleted)
-- VALUES 
--   (1, '原料库', '原料库', 'fabaosi_warehouse_type', 0, '', '', '原料存储库房', 'admin', NOW(), 'admin', NOW(), 0),
--   (2, '半成品库', '半成品库', 'fabaosi_warehouse_type', 0, '', '', '半成品存储库房', 'admin', NOW(), 'admin', NOW(), 0),
--   (3, '成品库', '成品库', 'fabaosi_warehouse_type', 0, '', '', '成品存储库房', 'admin', NOW(), 'admin', NOW(), 0),
--   (4, '备件库', '备件库', 'fabaosi_warehouse_type', 0, '', '', '备件存储库房', 'admin', NOW(), 'admin', NOW(), 0);
