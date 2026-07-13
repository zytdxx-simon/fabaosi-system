-- =============================================
-- 物资出库模块 - 菜单与权限 SQL
-- 说明：此脚本用于在数据库中添加"物资出库"菜单
-- 注意：请根据实际的 menu 表和 parentId 调整
-- =============================================

-- 添加菜单"物资出库"（请根据实际 parentId 调整，例如挂到 fabaosi 父菜单下）
-- 组件路径：fabaosi/materialOutbound/index
-- 路由路径：material-outbound
-- 权限标识前缀：fabaosi:material-outbound

-- 示例SQL（请根据实际情况调整）：
-- INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, status, tenant_id, creator, updater, create_time, update_time, deleted)
-- VALUES ('物资出库', '', 2, 10, <parent_menu_id>, 'material-outbound', 'ep:upload', 'fabaosi/materialOutbound/index', 0, 1, 'admin', 'admin', NOW(), NOW(), 0);

-- 对应权限按钮（在菜单管理界面中为"物资出库"添加按钮权限）：
-- fabaosi:material-outbound:query   - 物资出库查询
-- fabaosi:material-outbound:create  - 物资出库新增
-- fabaosi:material-outbound:update  - 物资出库修改
-- fabaosi:material-outbound:delete  - 物资出库删除
