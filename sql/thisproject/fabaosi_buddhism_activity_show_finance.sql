-- ----------------------------
-- 为佛事活动表添加是否显示财务信息字段
-- ----------------------------
ALTER TABLE `fabaosi_buddhism_activity` 
ADD COLUMN `show_finance` bit(1) NOT NULL DEFAULT b'1' COMMENT '是否显示财务信息' AFTER `registration_form_id`;
