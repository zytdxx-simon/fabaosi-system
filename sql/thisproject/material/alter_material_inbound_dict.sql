-- =====================================================
-- 物资入库模块 - 单位数据字典配置
-- 说明：将物资入库的单位选项从硬编码改为数据字典管理
-- 创建时间：2026-06-19
-- =====================================================

-- 1. 插入物资单位字典类型
INSERT INTO system_dict_type (name, type, status, remark, creator, create_time, updater, update_time, deleted)
VALUES ('物资单位', 'fabaosi_material_unit', 0, '物资入库模块-单位选项', 'admin', NOW(), 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    remark = VALUES(remark),
    updater = VALUES(updater),
    update_time = NOW();

-- 2. 插入物资单位字典数据
-- 箱
INSERT INTO system_dict_data (sort, label, value, dict_type, status, color_type, css_class, remark, creator, create_time, updater, update_time, deleted)
VALUES (1, '箱', '箱', 'fabaosi_material_unit', 0, 'primary', '', '箱', 'admin', NOW(), 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE 
    sort = VALUES(sort),
    label = VALUES(label),
    updater = VALUES(updater),
    update_time = NOW();

-- 桶
INSERT INTO system_dict_data (sort, label, value, dict_type, status, color_type, css_class, remark, creator, create_time, updater, update_time, deleted)
VALUES (2, '桶', '桶', 'fabaosi_material_unit', 0, 'success', '', '桶', 'admin', NOW(), 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE 
    sort = VALUES(sort),
    label = VALUES(label),
    updater = VALUES(updater),
    update_time = NOW();

-- 瓶
INSERT INTO system_dict_data (sort, label, value, dict_type, status, color_type, css_class, remark, creator, create_time, updater, update_time, deleted)
VALUES (3, '瓶', '瓶', 'fabaosi_material_unit', 0, 'warning', '', '瓶', 'admin', NOW(), 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE 
    sort = VALUES(sort),
    label = VALUES(label),
    updater = VALUES(updater),
    update_time = NOW();

-- 斤
INSERT INTO system_dict_data (sort, label, value, dict_type, status, color_type, css_class, remark, creator, create_time, updater, update_time, deleted)
VALUES (4, '斤', '斤', 'fabaosi_material_unit', 0, 'info', '', '斤', 'admin', NOW(), 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE 
    sort = VALUES(sort),
    label = VALUES(label),
    updater = VALUES(updater),
    update_time = NOW();

-- 件
INSERT INTO system_dict_data (sort, label, value, dict_type, status, color_type, css_class, remark, creator, create_time, updater, update_time, deleted)
VALUES (5, '件', '件', 'fabaosi_material_unit', 0, 'danger', '', '件', 'admin', NOW(), 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE 
    sort = VALUES(sort),
    label = VALUES(label),
    updater = VALUES(updater),
    update_time = NOW();

-- =====================================================
-- 执行完成后，物资入库页面的单位选项将从数据字典中读取
-- 存放库房将从库房管理模块中读取（仅显示启用状态的库房）
-- =====================================================
