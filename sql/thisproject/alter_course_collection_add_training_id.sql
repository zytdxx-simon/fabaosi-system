-- 课程合集表新增 training_id 字段
ALTER TABLE fabaosi_course_collection
ADD COLUMN training_id BIGINT DEFAULT NULL COMMENT '所属学修班ID' AFTER description;

-- 添加索引
ALTER TABLE fabaosi_course_collection
ADD INDEX idx_training_id (training_id);
