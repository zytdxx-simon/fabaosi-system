-- ============================================================
-- 住宿管理模块 - 字典数据
-- ============================================================

-- 字典类型
INSERT INTO `system_dict_type`(`name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
('住宿-人员分类', 'fabaosi_resident_category', 0, '住宿人员分类', '1', NOW(), '1', NOW(), b'0'),
('住宿-床位位置', 'fabaosi_bed_position', 0, '床位位置（上下铺等）', '1', NOW(), '1', NOW(), b'0'),
('住宿-床位状态', 'fabaosi_bed_status', 0, '床位占用状态', '1', NOW(), '1', NOW(), b'0'),
('住宿-人员来源', 'fabaosi_resident_source', 0, '住宿人员来源', '1', NOW(), '1', NOW(), b'0');

-- 字典数据：人员分类
INSERT INTO `system_dict_data`(`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
(1, '法师', 'fashi', 'fabaosi_resident_category', 0, 'success', '', '', '1', NOW(), '1', NOW(), b'0'),
(2, '居士', 'jushi', 'fabaosi_resident_category', 0, 'primary', '', '', '1', NOW(), '1', NOW(), b'0'),
(3, '义工', 'yigong', 'fabaosi_resident_category', 0, 'warning', '', '', '1', NOW(), '1', NOW(), b'0'),
(4, '访客', 'fangke', 'fabaosi_resident_category', 0, 'info', '', '', '1', NOW(), '1', NOW(), b'0'),
(5, '其他', 'qita', 'fabaosi_resident_category', 0, '', '', '', '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE `label` = VALUES(`label`), `status` = VALUES(`status`), `updater` = VALUES(`updater`), `update_time` = VALUES(`update_time`);

-- 字典数据：床位位置
INSERT INTO `system_dict_data`(`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
(1, '默认', 'default', 'fabaosi_bed_position', 0, 'info', '', '', '1', NOW(), '1', NOW(), b'0'),
(2, '上铺', 'upper', 'fabaosi_bed_position', 0, 'primary', '', '', '1', NOW(), '1', NOW(), b'0'),
(3, '下铺', 'lower', 'fabaosi_bed_position', 0, 'success', '', '', '1', NOW(), '1', NOW(), b'0'),
(4, '中铺', 'middle', 'fabaosi_bed_position', 0, 'warning', '', '', '1', NOW(), '1', NOW(), b'0');

-- 字典数据：床位状态
INSERT INTO `system_dict_data`(`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
(1, '空闲', '0', 'fabaosi_bed_status', 0, 'success', '', '', '1', NOW(), '1', NOW(), b'0'),
(2, '占用', '1', 'fabaosi_bed_status', 0, 'danger', '', '', '1', NOW(), '1', NOW(), b'0'),
(3, '停用', '2', 'fabaosi_bed_status', 0, 'info', '', '', '1', NOW(), '1', NOW(), b'0');

-- 字典数据：人员来源
INSERT INTO `system_dict_data`(`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
(1, '手动建档', '0', 'fabaosi_resident_source', 0, 'primary', '', '', '1', NOW(), '1', NOW(), b'0'),
(2, '活动报名', '1', 'fabaosi_resident_source', 0, 'success', '', '', '1', NOW(), '1', NOW(), b'0');
