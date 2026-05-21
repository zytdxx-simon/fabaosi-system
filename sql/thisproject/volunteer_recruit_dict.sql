-- ----------------------------
-- 志工招募类型数据字典
-- ----------------------------

-- 字典类型
INSERT INTO system_dict_type (name, type, status, deleted, creator, create_time, updater, update_time)
SELECT '志工招募类型', 'volunteer_recruit_type', 0, b'0', 'admin', NOW(), 'admin', NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM system_dict_type WHERE type = 'volunteer_recruit_type' AND deleted = b'0'
);

-- 获取字典类型ID
SET @dict_type_id = (SELECT id FROM system_dict_type WHERE type = 'volunteer_recruit_type' AND deleted = b'0' LIMIT 1);

-- 字典数据
INSERT INTO system_dict_data (dict_type, label, value, sort, status, color_type, css_class, deleted, creator, create_time, updater, update_time)
SELECT 'volunteer_recruit_type', '接待', 'RECEPTION', 1, 0, '', '', b'0', 'admin', NOW(), 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE dict_type = 'volunteer_recruit_type' AND value = 'RECEPTION' AND deleted = b'0');

INSERT INTO system_dict_data (dict_type, label, value, sort, status, color_type, css_class, deleted, creator, create_time, updater, update_time)
SELECT 'volunteer_recruit_type', '安单', 'SINGLE_ROOM_ARRANGE', 2, 0, '', '', b'0', 'admin', NOW(), 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE dict_type = 'volunteer_recruit_type' AND value = 'SINGLE_ROOM_ARRANGE' AND deleted = b'0');

INSERT INTO system_dict_data (dict_type, label, value, sort, status, color_type, css_class, deleted, creator, create_time, updater, update_time)
SELECT 'volunteer_recruit_type', '洗碗', 'DISH_WASHING', 3, 0, '', '', b'0', 'admin', NOW(), 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE dict_type = 'volunteer_recruit_type' AND value = 'DISH_WASHING' AND deleted = b'0');

INSERT INTO system_dict_data (dict_type, label, value, sort, status, color_type, css_class, deleted, creator, create_time, updater, update_time)
SELECT 'volunteer_recruit_type', '行堂', 'DINING_HALL_SERVICE', 4, 0, '', '', b'0', 'admin', NOW(), 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE dict_type = 'volunteer_recruit_type' AND value = 'DINING_HALL_SERVICE' AND deleted = b'0');

INSERT INTO system_dict_data (dict_type, label, value, sort, status, color_type, css_class, deleted, creator, create_time, updater, update_time)
SELECT 'volunteer_recruit_type', '插花', 'FLOWER_ARRANGEMENT', 5, 0, '', '', b'0', 'admin', NOW(), 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE dict_type = 'volunteer_recruit_type' AND value = 'FLOWER_ARRANGEMENT' AND deleted = b'0');

INSERT INTO system_dict_data (dict_type, label, value, sort, status, color_type, css_class, deleted, creator, create_time, updater, update_time)
SELECT 'volunteer_recruit_type', '摄影', 'PHOTOGRAPHY', 6, 0, '', '', b'0', 'admin', NOW(), 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE dict_type = 'volunteer_recruit_type' AND value = 'PHOTOGRAPHY' AND deleted = b'0');

INSERT INTO system_dict_data (dict_type, label, value, sort, status, color_type, css_class, deleted, creator, create_time, updater, update_time)
SELECT 'volunteer_recruit_type', '编校', 'EDITING_PROOFREADING', 7, 0, '', '', b'0', 'admin', NOW(), 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE dict_type = 'volunteer_recruit_type' AND value = 'EDITING_PROOFREADING' AND deleted = b'0');

INSERT INTO system_dict_data (dict_type, label, value, sort, status, color_type, css_class, deleted, creator, create_time, updater, update_time)
SELECT 'volunteer_recruit_type', '音频处理', 'AUDIO_PROCESSING', 8, 0, '', '', b'0', 'admin', NOW(), 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE dict_type = 'volunteer_recruit_type' AND value = 'AUDIO_PROCESSING' AND deleted = b'0');

INSERT INTO system_dict_data (dict_type, label, value, sort, status, color_type, css_class, deleted, creator, create_time, updater, update_time)
SELECT 'volunteer_recruit_type', '视频制作', 'VIDEO_PRODUCTION', 9, 0, '', '', b'0', 'admin', NOW(), 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE dict_type = 'volunteer_recruit_type' AND value = 'VIDEO_PRODUCTION' AND deleted = b'0');

INSERT INTO system_dict_data (dict_type, label, value, sort, status, color_type, css_class, deleted, creator, create_time, updater, update_time)
SELECT 'volunteer_recruit_type', '会务', 'CONFERENCE_SERVICE', 10, 0, '', '', b'0', 'admin', NOW(), 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE dict_type = 'volunteer_recruit_type' AND value = 'CONFERENCE_SERVICE' AND deleted = b'0');

INSERT INTO system_dict_data (dict_type, label, value, sort, status, color_type, css_class, deleted, creator, create_time, updater, update_time)
SELECT 'volunteer_recruit_type', '活动策划', 'EVENT_PLANNING', 11, 0, '', '', b'0', 'admin', NOW(), 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE dict_type = 'volunteer_recruit_type' AND value = 'EVENT_PLANNING' AND deleted = b'0');

SELECT '志工招募字典数据配置完成' AS message;
