-- =============================================
-- 物资分类模块 - 菜单与权限 SQL
-- 说明：此脚本用于在数据库中添加"物资分类"菜单
-- 注意：请根据实际的 menu 表和 parentId 调整
-- =============================================

-- 添加菜单"物资分类"（请根据实际 parentId 调整，例如挂到 fabaosi 父菜单下）
-- 组件路径：fabaosi/materialCategory/index
-- 路由路径：material-category
-- 权限标识前缀：fabaosi:material-category

-- 示例SQL（请根据实际情况调整）：
-- INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, status, tenant_id, creator, updater, create_time, update_time, deleted)
-- VALUES ('物资分类', '', 2, 10, <parent_menu_id>, 'material-category', 'ep:box', 'fabaosi/materialCategory/index', 0, 1, 'admin', 'admin', NOW(), NOW(), 0);

-- 对应权限按钮（在菜单管理界面中为"物资分类"添加按钮权限）：
-- fabaosi:material-category:query   - 物资分类查询
-- fabaosi:material-category:create  - 物资分类新增
-- fabaosi:material-category:update  - 物资分类修改
-- fabaosi:material-category:delete  - 物资分类删除
