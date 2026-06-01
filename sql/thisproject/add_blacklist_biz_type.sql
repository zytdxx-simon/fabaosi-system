-- 为黑名单表添加业务类型字段
-- 用于区分活动黑名单和住宿黑名单

ALTER TABLE `fabaosi_blacklist` 
ADD COLUMN `biz_type` varchar(50) DEFAULT 'activity' COMMENT '业务类型：activity-活动，accommodation-住宿' AFTER `blacklist_type`;

-- 更新现有数据，默认为活动业务类型
UPDATE `fabaosi_blacklist` SET `biz_type` = 'activity' WHERE `biz_type` IS NULL;
