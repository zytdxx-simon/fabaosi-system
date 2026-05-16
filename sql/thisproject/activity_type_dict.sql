-- 添加活动类型数据字典
-- 字典类型：fabaosi_activity_type

-- 插入字典类型
INSERT INTO `system_dict_type` (`name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('活动类型', 'fabaosi_activity_type', 0, '移动端活动列表分类', 'admin', NOW(), 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE `name` = '活动类型', `remark` = '移动端活动列表分类', `updater` = 'admin', `update_time` = NOW();

-- 插入字典数据
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES 
(1, '法会', '法会', 'fabaosi_activity_type', 0, 'default', '', '法会共修类活动', 'admin', NOW(), 'admin', NOW(), 0),
(2, '禅修', '禅修', 'fabaosi_activity_type', 0, 'default', '', '禅修体验类活动', 'admin', NOW(), 'admin', NOW(), 0),
(3, '文化', '文化', 'fabaosi_activity_type', 0, 'default', '', '文化活动类', 'admin', NOW(), 'admin', NOW(), 0),
(4, '公益', '公益', 'fabaosi_activity_type', 0, 'default', '', '公益慈善类活动', 'admin', NOW(), 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE `label` = VALUES(`label`), `updater` = 'admin', `update_time` = NOW();
