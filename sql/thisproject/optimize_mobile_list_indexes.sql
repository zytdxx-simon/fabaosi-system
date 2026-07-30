-- ============================================================================
-- 移动端列表性能优化索引脚本
--
-- 优化目标：
--   1) 课程列表（学修班下课程，按状态/标签查询）
--   2) 学修班列表（按状态+排序）
--   3) 活动列表（按状态+活动类型+排序）
--   4) 表单提交统计（按业务+状态分组）
--
-- 适用版本：MySQL 5.7+ / 8.0
-- 执行方式：备份后在线执行，ALTER TABLE 对 InnoDB 通常为 INPLACE 算法
-- ============================================================================

-- 1. 课程表 fabaosi_course（移动端按 trainingId+status 拉课程，按 sortOrder 排序）
ALTER TABLE `fabaosi_course`
    ADD INDEX `idx_training_status` (`training_id`, `status`, `deleted`),
    ADD INDEX `idx_status_sort` (`status`, `sort_order`, `id`),
    ADD INDEX `idx_course_tag_id` (`course_tag_id`);

-- 2. 学修班表 fabaosi_training（移动端按 status=ENABLE 列出，按 sort ASC 排序）
ALTER TABLE `fabaosi_training`
    ADD INDEX `idx_status_sort` (`status`, `sort`, `id`);

-- 3. 活动表 fabaosi_activity（移动端按 status+activity_type 过滤 + 排序）
ALTER TABLE `fabaosi_activity`
    ADD INDEX `idx_status_type_start` (`status`, `activity_type`, `start_time`);

-- 4. 表单提交表 fabaosi_form_submission（批量 GROUP BY biz_type+biz_id+status）
-- 已有 idx_biz(biz_type, biz_id) 是前缀索引，可继续走；新增 status 后过滤更精准
ALTER TABLE `fabaosi_form_submission`
    ADD INDEX `idx_biz_status` (`biz_type`, `biz_id`, `status`);

-- 5. 课程合集关联表 fabaosi_course_collection_course（合集详情查课程ID）
-- 已有 idx_collection_id 和 idx_course_id，无需新增

-- ============================================================================
-- 执行完毕后，可运行以下命令验证索引是否生效：
--   SHOW INDEX FROM fabaosi_course;
--   SHOW INDEX FROM fabaosi_training;
--   SHOW INDEX FROM fabaosi_activity;
--   SHOW INDEX FROM fabaosi_form_submission;
--
-- 用 EXPLAIN 验证关键查询走索引：
--   EXPLAIN SELECT * FROM fabaosi_course
--     WHERE training_id = 1 AND status = 'ENABLE' AND deleted = 0
--     ORDER BY sort_order ASC, id DESC LIMIT 20;
--
--   EXPLAIN SELECT biz_id, COUNT(*) FROM fabaosi_form_submission
--     WHERE deleted = 0 AND biz_type = 'training' AND status != 2
--       AND biz_id IN (1,2,3) GROUP BY biz_id;
-- ============================================================================
