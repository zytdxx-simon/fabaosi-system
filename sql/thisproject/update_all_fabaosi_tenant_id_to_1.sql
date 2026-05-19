-- 更新所有fabaosi开头表的tenant_id为1
-- 根据dump文件分析，以下表包含tenant_id字段
-- 执行前请备份数据库

-- 1. fabaosi_activity
UPDATE `fabaosi_activity` SET `tenant_id` = 1;

-- 2. fabaosi_app_user
UPDATE `fabaosi_app_user` SET `tenant_id` = 1;

-- 3. fabaosi_bed
UPDATE `fabaosi_bed` SET `tenant_id` = 1;

-- 4. fabaosi_bed_hierarchy
UPDATE `fabaosi_bed_hierarchy` SET `tenant_id` = 1;

-- 5. fabaosi_bed_occupancy
UPDATE `fabaosi_bed_occupancy` SET `tenant_id` = 1;

-- 6. fabaosi_blacklist
UPDATE `fabaosi_blacklist` SET `tenant_id` = 1;

-- 7. fabaosi_building
UPDATE `fabaosi_building` SET `tenant_id` = 1;

-- 8. fabaosi_form
UPDATE `fabaosi_form` SET `tenant_id` = 1;

-- 9. fabaosi_form_field
UPDATE `fabaosi_form_field` SET `tenant_id` = 1;

-- 10. fabaosi_form_field_def
UPDATE `fabaosi_form_field_def` SET `tenant_id` = 1;

-- 11. fabaosi_form_submission
UPDATE `fabaosi_form_submission` SET `tenant_id` = 1;

-- 12. fabaosi_form_submission_value
UPDATE `fabaosi_form_submission_value` SET `tenant_id` = 1;

-- 13. fabaosi_resident
UPDATE `fabaosi_resident` SET `tenant_id` = 1;

-- 14. fabaosi_room
UPDATE `fabaosi_room` SET `tenant_id` = 1;

-- 15. fabaosi_room_type
UPDATE `fabaosi_room_type` SET `tenant_id` = 1;

-- 16. fabaosi_unit
UPDATE `fabaosi_unit` SET `tenant_id` = 1;

-- 17. fabaosi_wechat_link
UPDATE `fabaosi_wechat_link` SET `tenant_id` = 1;

-- 注意：fabaosi_app_user_token 表没有tenant_id字段，无需更新

-- 验证更新结果
SELECT 'fabaosi_activity' AS table_name, COUNT(*) AS count, tenant_id FROM fabaosi_activity GROUP BY tenant_id
UNION ALL
SELECT 'fabaosi_app_user', COUNT(*), tenant_id FROM fabaosi_app_user GROUP BY tenant_id
UNION ALL
SELECT 'fabaosi_bed', COUNT(*), tenant_id FROM fabaosi_bed GROUP BY tenant_id
UNION ALL
SELECT 'fabaosi_bed_hierarchy', COUNT(*), tenant_id FROM fabaosi_bed_hierarchy GROUP BY tenant_id
UNION ALL
SELECT 'fabaosi_bed_occupancy', COUNT(*), tenant_id FROM fabaosi_bed_occupancy GROUP BY tenant_id
UNION ALL
SELECT 'fabaosi_blacklist', COUNT(*), tenant_id FROM fabaosi_blacklist GROUP BY tenant_id
UNION ALL
SELECT 'fabaosi_building', COUNT(*), tenant_id FROM fabaosi_building GROUP BY tenant_id
UNION ALL
SELECT 'fabaosi_form', COUNT(*), tenant_id FROM fabaosi_form GROUP BY tenant_id
UNION ALL
SELECT 'fabaosi_form_field', COUNT(*), tenant_id FROM fabaosi_form_field GROUP BY tenant_id
UNION ALL
SELECT 'fabaosi_form_field_def', COUNT(*), tenant_id FROM fabaosi_form_field_def GROUP BY tenant_id
UNION ALL
SELECT 'fabaosi_form_submission', COUNT(*), tenant_id FROM fabaosi_form_submission GROUP BY tenant_id
UNION ALL
SELECT 'fabaosi_form_submission_value', COUNT(*), tenant_id FROM fabaosi_form_submission_value GROUP BY tenant_id
UNION ALL
SELECT 'fabaosi_resident', COUNT(*), tenant_id FROM fabaosi_resident GROUP BY tenant_id
UNION ALL
SELECT 'fabaosi_room', COUNT(*), tenant_id FROM fabaosi_room GROUP BY tenant_id
UNION ALL
SELECT 'fabaosi_room_type', COUNT(*), tenant_id FROM fabaosi_room_type GROUP BY tenant_id
UNION ALL
SELECT 'fabaosi_unit', COUNT(*), tenant_id FROM fabaosi_unit GROUP BY tenant_id
UNION ALL
SELECT 'fabaosi_wechat_link', COUNT(*), tenant_id FROM fabaosi_wechat_link GROUP BY tenant_id
ORDER BY table_name;
