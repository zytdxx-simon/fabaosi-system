-- 为学修课程表添加"是否开放报名"字段
ALTER TABLE `fabaosi_training` ADD COLUMN `open_registration` varchar(20) NOT NULL DEFAULT 'OPEN' COMMENT '是否开放报名（OPEN-开放 / CLOSED-关闭）' AFTER `form_id`;

-- 更新已有数据，默认全部开放报名
UPDATE `fabaosi_training` SET `open_registration` = 'OPEN' WHERE `open_registration` IS NULL OR `open_registration` = '';
