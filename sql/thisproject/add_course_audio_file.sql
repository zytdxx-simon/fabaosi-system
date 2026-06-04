-- 为课程表添加音频文件字段
ALTER TABLE `fabaosi_course` 
ADD COLUMN `audio_file` varchar(500) DEFAULT NULL COMMENT '音频文件URL（仅音频类型课程使用）' 
AFTER `cover_image`;
