-- 为活动表添加作者和封面图片字段
ALTER TABLE `fabaosi_activity` 
ADD COLUMN `author` varchar(128) DEFAULT NULL COMMENT '作者' AFTER `title`,
ADD COLUMN `cover_image` varchar(512) DEFAULT NULL COMMENT '封面图片URL' AFTER `author`,
ADD COLUMN `has_registration_form` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否有报名表单' AFTER `need_accommodation`;

-- 添加索引
ALTER TABLE `fabaosi_activity` 
ADD KEY `idx_author` (`author`);
