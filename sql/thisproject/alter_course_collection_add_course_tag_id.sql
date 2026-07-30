-- 课程合集表新增课程标签ID字段
ALTER TABLE fabaosi_course_collection
ADD COLUMN IF NOT EXISTS course_tag_id BIGINT DEFAULT NULL COMMENT '课程标签ID' AFTER training_id;

ALTER TABLE fabaosi_course_collection
ADD INDEX idx_course_tag_id (course_tag_id);
