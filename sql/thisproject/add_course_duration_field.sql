-- 为课程表添加课程时长字段（单位：秒）
ALTER TABLE `fabaosi_course` 
ADD COLUMN `course_duration` INT NULL DEFAULT NULL COMMENT '课程时长（秒）' AFTER `audio_file`;
