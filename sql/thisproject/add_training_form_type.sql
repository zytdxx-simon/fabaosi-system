-- 1. 在 fabaosi_form_type 数据字典中增加 training 类型
-- 先查看当前最大 sort
SELECT MAX(sort) FROM system_dict_data WHERE dict_type = 'fabaosi_form_type';

-- 插入学修表类型（请根据实际 sort 值调整）
INSERT INTO system_dict_data (sort, label, value, dict_type, status, color_type, css_class, remark, creator, create_time, updater, update_time, deleted)
VALUES (30, '学修表', 'training', 'fabaosi_form_type', 0, 'primary', '', '学修报名表单', 'admin', NOW(), 'admin', NOW(), 0);
