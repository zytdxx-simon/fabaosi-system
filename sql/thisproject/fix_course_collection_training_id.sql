-- 修复已有课程合集的 training_id：根据其关联课程的 training_id 推导
-- 先查看当前合集的 training_id 情况
SELECT cc.id, cc.name, cc.training_id, 
       (SELECT c.training_id FROM fabaosi_course c 
        INNER JOIN fabaosi_course_collection_course ccc ON c.id = ccc.course_id 
        WHERE ccc.collection_id = cc.id AND c.deleted = b'0' 
        LIMIT 1) AS derived_training_id
FROM fabaosi_course_collection cc
WHERE cc.deleted = b'0';

-- 根据关联课程更新 training_id（取第一个课程的 training_id）
UPDATE fabaosi_course_collection cc
SET cc.training_id = (
    SELECT c.training_id FROM fabaosi_course c 
    INNER JOIN fabaosi_course_collection_course ccc ON c.id = ccc.course_id 
    WHERE ccc.collection_id = cc.id AND c.deleted = b'0' 
    LIMIT 1
)
WHERE cc.deleted = b'0' 
  AND cc.training_id IS NULL;

-- 验证更新结果
SELECT id, name, training_id 
FROM fabaosi_course_collection 
WHERE deleted = b'0';
