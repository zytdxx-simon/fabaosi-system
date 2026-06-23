-- 为课程表添加"浏览人次"字段
ALTER TABLE `fabaosi_course` ADD COLUMN `view_count` int NOT NULL DEFAULT 0 COMMENT '浏览人次' AFTER `click_count`;

-- 更新已有数据，默认浏览人次为0
UPDATE `fabaosi_course` SET `view_count` = 0 WHERE `view_count` IS NULL;
