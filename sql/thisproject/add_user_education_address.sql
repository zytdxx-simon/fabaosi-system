-- 为 fabaosi_app_user 表添加 education 和 address 字段

ALTER TABLE `fabaosi_app_user`
ADD COLUMN `education` VARCHAR(50) NULL DEFAULT NULL COMMENT '文化程度（字典：fabaosi_education）' AFTER `gender`,
ADD COLUMN `address` VARCHAR(200) NULL DEFAULT NULL COMMENT '地址' AFTER `education`;
