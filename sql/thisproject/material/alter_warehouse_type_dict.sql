-- =====================================================
-- 库房管理模块 - 库房类型数据字典配置
-- 说明：将库房管理的库房类型选项从硬编码改为数据字典管理
-- 创建时间：2026-06-19
-- =====================================================

-- 1. 插入库房类型字典类型
INSERT INTO system_dict_type (name, type, status, remark, creator, create_time, updater, update_time, deleted)
VALUES ('库房类型', 'fabaosi_warehouse_type', 0, '库房管理模块-库房类型选项', 'admin', NOW(), 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    remark = VALUES(remark),
    updater = VALUES(updater),
    update_time = NOW();

-- 2. 插入库房类型字典数据
-- 日常用品库
INSERT INTO system_dict_data (sort, label, value, dict_type, status, color_type, css_class, remark, creator, create_time, updater, update_time, deleted)
VALUES (1, '日常用品库', '日常用品库', 'fabaosi_warehouse_type', 0, 'primary', '', '日常用品库', 'admin', NOW(), 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE 
    sort = VALUES(sort),
    label = VALUES(label),
    updater = VALUES(updater),
    update_time = NOW();

-- 法器佛具库
INSERT INTO system_dict_data (sort, label, value, dict_type, status, color_type, css_class, remark, creator, create_time, updater, update_time, deleted)
VALUES (2, '法器佛具库', '法器佛具库', 'fabaosi_warehouse_type', 0, 'success', '', '法器佛具库', 'admin', NOW(), 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE 
    sort = VALUES(sort),
    label = VALUES(label),
    updater = VALUES(updater),
    update_time = NOW();

-- 工程库
INSERT INTO system_dict_data (sort, label, value, dict_type, status, color_type, css_class, remark, creator, create_time, updater, update_time, deleted)
VALUES (3, '工程库', '工程库', 'fabaosi_warehouse_type', 0, 'warning', '', '工程库', 'admin', NOW(), 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE 
    sort = VALUES(sort),
    label = VALUES(label),
    updater = VALUES(updater),
    update_time = NOW();

-- 备件库
INSERT INTO system_dict_data (sort, label, value, dict_type, status, color_type, css_class, remark, creator, create_time, updater, update_time, deleted)
VALUES (4, '备件库', '备件库', 'fabaosi_warehouse_type', 0, 'info', '', '备件库', 'admin', NOW(), 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE 
    sort = VALUES(sort),
    label = VALUES(label),
    updater = VALUES(updater),
    update_time = NOW();

-- =====================================================
-- 执行完成后，库房管理页面的库房类型选项将从数据字典中读取
-- =====================================================
