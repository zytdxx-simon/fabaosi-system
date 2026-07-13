-- =============================================
-- 物资入库模块 - 菜单与权限 SQL
-- 说明：此脚本用于在数据库中添加"物资入库"菜单
-- 注意：请根据实际的 menu 表和 parentId 调整
-- =============================================

-- 添加菜单"物资入库"（请根据实际 parentId 调整，例如挂到 fabaosi 父菜单下）
-- 组件路径：fabaosi/materialInbound/index
-- 路由路径：material-inbound
-- 权限标识前缀：fabaosi:material-inbound

-- 示例SQL（请根据实际情况调整）：
-- INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, status, tenant_id, creator, updater, create_time, update_time, deleted)
-- VALUES ('物资入库', '', 2, 10, <parent_menu_id>, 'material-inbound', 'ep:download', 'fabaosi/materialInbound/index', 0, 1, 'admin', 'admin', NOW(), NOW(), 0);

-- 对应权限按钮（在菜单管理界面中为"物资入库"添加按钮权限）：
-- fabaosi:material-inbound:query   - 物资入库查询
-- fabaosi:material-inbound:create  - 物资入库新增
-- fabaosi:material-inbound:update  - 物资入库修改
-- fabaosi:material-inbound:delete  - 物资入库删除
