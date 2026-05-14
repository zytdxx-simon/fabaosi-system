-- 为 fabaosi_activity 表添加 accommodation_form_id 字段
-- 用于关联住宿表单

ALTER TABLE `fabaosi_activity`
ADD COLUMN `accommodation_form_id` bigint DEFAULT NULL COMMENT '关联住宿表单编号' AFTER `need_accommodation`;
