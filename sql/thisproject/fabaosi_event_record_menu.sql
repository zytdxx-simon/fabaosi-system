-- =============================================
-- 大事记录模块 - 菜单与权限 SQL
-- 说明：此脚本用于在数据库中添加"大事记录"菜单
-- 注意：请根据实际的 menu 表和 parentId 调整
-- =============================================

-- 添加菜单"大事记录"（请根据实际 parentId 调整，例如挂到 fabaosi 父菜单下）
-- 组件路径：fabaosi/eventRecord/index
-- 路由路径：event-record
-- 权限标识前缀：fabaosi:event-record

-- 示例SQL（请根据实际情况调整）：
-- INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, status, tenant_id, creator, updater, create_time, update_time, deleted)
-- VALUES ('大事记录', '', 2, 10, <parent_menu_id>, 'event-record', 'ep:document', 'fabaosi/eventRecord/index', 0, 1, 'admin', 'admin', NOW(), NOW(), 0);

-- 对应权限按钮（在菜单管理界面中为"大事记录"添加按钮权限）：
-- fabaosi:event-record:query   - 大事记录查询
-- fabaosi:event-record:create  - 大事记录新增
-- fabaosi:event-record:update  - 大事记录修改
-- fabaosi:event-record:delete  - 大事记录删除

-- =============================================
-- 事务类型数据字典已在 fabaosi_event_record.sql 中创建
-- 字典类型：fabaosi_event_type
-- 字典数据：
--   - 正常学修
--   - 今日放香
--   - 出坡
-- =============================================
