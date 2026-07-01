-- ============================================================
-- 法宝寺数据库索引优化方案
-- 生成时间: 2026-06-27
-- 目的: 优化查询性能,解决数据库返回慢的问题
-- ============================================================

-- 使用说明:
-- 1. 此脚本添加缺失的关键索引
-- 2. 所有索引都考虑了实际业务查询场景
-- 3. 执行前请备份数据库
-- 4. 建议在业务低峰期执行
-- 5. 添加索引后使用 EXPLAIN 分析查询计划验证效果

-- ============================================================
-- 一、住宿管理模块索引优化
-- ============================================================

-- 1. fabaosi_bed 床位表
-- 问题: 缺少status、parent_type+parent_id组合索引,导致床位查询慢
-- 场景: 床位列表查询、按状态过滤、按挂载层级查询
ALTER TABLE `fabaosi_bed` 
  ADD INDEX `idx_status_deleted` (`status`, `deleted`, `tenant_id`) COMMENT '状态+删除标记+租户联合索引',
  ADD INDEX `idx_parent_type_id` (`parent_type`, `parent_id`, `deleted`) COMMENT '挂载层级联合索引',
  ADD INDEX `idx_gender_status` (`gender`, `status`, `deleted`) COMMENT '性别+状态查询索引',
  ADD INDEX `idx_tenant_deleted` (`tenant_id`, `deleted`) COMMENT '租户+删除标记基础索引';

-- 2. fabaosi_bed_occupancy 床位占用记录表
-- 问题: status索引不够,缺少组合索引优化入住历史查询
-- 场景: 查询在住记录、按床位查询历史、按人员查询历史
ALTER TABLE `fabaosi_bed_occupancy` 
  ADD INDEX `idx_bed_status_deleted` (`bed_id`, `status`, `deleted`) COMMENT '床位+状态+删除标记',
  ADD INDEX `idx_resident_status_deleted` (`resident_id`, `status`, `deleted`) COMMENT '人员+状态+删除标记',
  ADD INDEX `idx_status_checkin` (`status`, `check_in_time`, `deleted`) COMMENT '状态+入住时间组合索引',
  ADD INDEX `idx_tenant_deleted` (`tenant_id`, `deleted`) COMMENT '租户+删除标记基础索引';

-- 3. fabaosi_resident 住宿人员档案表
-- 问题: 缺少source_type、status、phone等常用查询字段的索引
-- 场景: 按来源查询、按状态查询、手机号查重、姓名搜索
ALTER TABLE `fabaosi_resident` 
  ADD INDEX `idx_source_type_deleted` (`source_type`, `deleted`, `tenant_id`) COMMENT '来源类型索引',
  ADD INDEX `idx_status_deleted` (`status`, `deleted`, `tenant_id`) COMMENT '状态索引',
  ADD INDEX `idx_phone_deleted` (`phone`, `deleted`) COMMENT '手机号查重索引',
  ADD INDEX `idx_name_deleted` (`name`, `deleted`) COMMENT '姓名搜索索引',
  ADD INDEX `idx_category_status` (`category`, `status`, `deleted`) COMMENT '分类+状态查询',
  ADD INDEX `idx_source_submission` (`source_submission_id`, `deleted`) COMMENT '来源报名表ID索引',
  ADD INDEX `idx_current_bed` (`current_bed_id`, `deleted`) COMMENT '当前床位查询',
  ADD INDEX `idx_tenant_deleted` (`tenant_id`, `deleted`) COMMENT '租户+删除标记基础索引';

-- 4. fabaosi_room 房间表
-- 问题: 缺少gender、unit_id+gender组合索引
-- 场景: 按性别过滤房间、单元下房间列表
ALTER TABLE `fabaosi_room` 
  ADD INDEX `idx_unit_gender_deleted` (`unit_id`, `gender`, `deleted`) COMMENT '单元+性别联合索引',
  ADD INDEX `idx_gender_deleted` (`gender`, `deleted`, `tenant_id`) COMMENT '性别过滤索引',
  ADD INDEX `idx_tenant_deleted` (`tenant_id`, `deleted`) COMMENT '租户+删除标记基础索引';

-- 5. fabaosi_building 楼栋表
-- 问题: 缺少room_type组合索引
-- 场景: 按住房类型查询楼栋列表
ALTER TABLE `fabaosi_building` 
  ADD INDEX `idx_roomtype_deleted` (`room_type_id`, `deleted`, `tenant_id`) COMMENT '住房类型索引',
  ADD INDEX `idx_tenant_deleted` (`tenant_id`, `deleted`) COMMENT '租户+删除标记基础索引';

-- 6. fabaosi_unit 单元表
-- 问题: 缺少building_id组合索引
-- 场景: 按楼栋查询单元列表
ALTER TABLE `fabaosi_unit` 
  ADD INDEX `idx_building_deleted` (`building_id`, `deleted`, `tenant_id`) COMMENT '楼栋索引',
  ADD INDEX `idx_tenant_deleted` (`tenant_id`, `deleted`) COMMENT '租户+删除标记基础索引';

-- 7. fabaosi_room_type 住房类型表
-- 问题: 缺少gender、sort排序索引
-- 场景: 按性别类型过滤、排序查询
ALTER TABLE `fabaosi_room_type` 
  ADD INDEX `idx_gender_sort_deleted` (`gender`, `sort`, `deleted`) COMMENT '性别+排序索引',
  ADD INDEX `idx_tenant_deleted` (`tenant_id`, `deleted`) COMMENT '租户+删除标记基础索引';

-- ============================================================
-- 二、表单提交模块索引优化
-- ============================================================

-- 8. fabaosi_form_submission 表单提交主表
-- 问题: 缺少submitter_user_id、status+submit_time组合索引
-- 场景: 查询用户提交记录、按状态和时间范围查询、业务类型查询
ALTER TABLE `fabaosi_form_submission` 
  ADD INDEX `idx_submitter_status` (`submitter_user_id`, `status`, `deleted`) COMMENT '提交人+状态索引',
  ADD INDEX `idx_status_submittime` (`status`, `submit_time`, `deleted`) COMMENT '状态+提交时间索引',
  ADD INDEX `idx_biz_status` (`biz_type`, `biz_id`, `status`, `deleted`) COMMENT '业务+状态联合索引',
  ADD INDEX `idx_submittime_desc` (`submit_time` DESC, `deleted`) COMMENT '提交时间倒序索引',
  ADD INDEX `idx_tenant_deleted` (`tenant_id`, `deleted`) COMMENT '租户+删除标记基础索引';

-- 9. fabaosi_form_submission_value 表单字段值表
-- 问题: 缺少submission_id+field_code组合索引
-- 场景: 查询某个提交的所有字段值、按字段代码查询
ALTER TABLE `fabaosi_form_submission_value` 
  ADD INDEX `idx_submission_field` (`submission_id`, `field_code`, `deleted`) COMMENT '提交ID+字段代码',
  ADD INDEX `idx_submission_deleted` (`submission_id`, `deleted`) COMMENT '提交ID索引',
  ADD INDEX `idx_fieldcode_value` (`field_code`, `field_value`(50), `deleted`) COMMENT '字段代码+值索引',
  ADD INDEX `idx_tenant_deleted` (`tenant_id`, `deleted`) COMMENT '租户+删除标记基础索引';

-- 10. fabaosi_form_field_def 字段定义表
-- 问题: 缺少form_id索引
-- 场景: 查询某个表单的所有字段定义
ALTER TABLE `fabaosi_form_field_def` 
  ADD INDEX `idx_form_deleted` (`form_id`, `deleted`, `tenant_id`) COMMENT '表单ID索引',
  ADD INDEX `idx_sort_deleted` (`sort`, `deleted`) COMMENT '排序索引';

-- ============================================================
-- 三、活动管理模块索引优化
-- ============================================================

-- 11. fabaosi_activity 活动表
-- 问题: 缺少status、activity_type、start_time+end_time组合索引
-- 场景: 按状态查询活动、按类型筛选、时间范围查询
ALTER TABLE `fabaosi_activity` 
  ADD INDEX `idx_status_deleted` (`status`, `deleted`, `tenant_id`) COMMENT '状态索引',
  ADD INDEX `idx_activitytype_status` (`activity_type`, `status`, `deleted`) COMMENT '类型+状态索引',
  ADD INDEX `idx_start_end_time` (`start_time`, `end_time`, `deleted`) COMMENT '时间范围索引',
  ADD INDEX `idx_need_accommodation` (`need_accommodation`, `deleted`) COMMENT '是否住宿过滤',
  ADD INDEX `idx_tenant_deleted` (`tenant_id`, `deleted`) COMMENT '租户+删除标记基础索引';

-- ============================================================
-- 四、用户管理模块索引优化
-- ============================================================

-- 12. fabaosi_app_user 移动端用户表
-- 问题: mobile已有唯一索引,但缺少audit_status、status组合索引
-- 场景: 按审核状态查询用户、按状态筛选、注册时间排序
ALTER TABLE `fabaosi_app_user` 
  ADD INDEX `idx_audit_status_deleted` (`audit_status`, `deleted`, `tenant_id`) COMMENT '审核状态索引',
  ADD INDEX `idx_status_deleted` (`status`, `deleted`, `tenant_id`) COMMENT '用户状态索引',
  ADD INDEX `idx_audit_register` (`audit_status`, `register_time`, `deleted`) COMMENT '审核状态+注册时间',
  ADD INDEX `idx_name_deleted` (`name`, `deleted`) COMMENT '姓名搜索索引',
  ADD INDEX `idx_tenant_deleted` (`tenant_id`, `deleted`) COMMENT '租户+删除标记基础索引';

-- 注意: uk_mobile 和 idx_mobile 重复,可删除idx_mobile
-- ALTER TABLE `fabaosi_app_user` DROP INDEX `idx_mobile`;

-- 13. fabaosi_app_user_token Token表
-- 问题: expires_time索引不够,缺少user_id+expires_time组合
-- 场景: Token验证、清理过期Token、用户Token查询
ALTER TABLE `fabaosi_app_user_token` 
  ADD INDEX `idx_user_expires` (`user_id`, `expires_time`, `deleted`) COMMENT '用户+过期时间',
  ADD INDEX `idx_expires_deleted` (`expires_time`, `deleted`) COMMENT '过期时间+删除标记';

-- ============================================================
-- 五、佛事管理模块索引优化
-- ============================================================

-- 14. fabaosi_buddhism 佛事表
-- 问题: 缺少type+status组合索引
-- 场景: 按类型和状态查询佛事列表
ALTER TABLE `fabaosi_buddhism` 
  ADD INDEX `idx_type_status_sort` (`type`, `status`, `sort`, `deleted`) COMMENT '类型+状态+排序';

-- 15. fabaosi_buddhism_activity 佛事活动表
-- 问题: 缺少buddhism_type+start_time组合索引
-- 场景: 按佛事类型和时间查询活动
ALTER TABLE `fabaosi_buddhism_activity` 
  ADD INDEX `idx_type_start_deleted` (`buddhism_type`, `start_time`, `deleted`) COMMENT '类型+开始时间',
  ADD INDEX `idx_start_end_deleted` (`start_time`, `end_time`, `deleted`) COMMENT '时间范围索引';

-- ============================================================
-- 六、黑名单模块索引优化
-- ============================================================

-- 16. fabaosi_blacklist 黑名单表
-- 问题: 缺少phone+biz_type、blacklist_type组合索引
-- 场景: 黑名单检测(手机号+业务类型)、按类型查询
ALTER TABLE `fabaosi_blacklist` 
  ADD INDEX `idx_phone_biztype_deleted` (`phone`, `biz_type`, `deleted`) COMMENT '手机号+业务类型',
  ADD INDEX `idx_name_biztype_deleted` (`name`, `biz_type`, `deleted`) COMMENT '姓名+业务类型',
  ADD INDEX `idx_blacklisttype_deleted` (`blacklist_type`, `deleted`, `tenant_id`) COMMENT '黑名单类型',
  ADD INDEX `idx_activity_biztype` (`activity_id`, `biz_type`, `deleted`) COMMENT '活动ID+业务类型';

-- ============================================================
-- 七、房间快照模块索引优化
-- ============================================================

-- 17. fabaosi_room_daily_snapshot 房间每日快照表
-- 问题: snapshot_date索引不够,缺少room_id+snapshot_date组合
-- 场景: 查询某天的房间快照、查询某个房间的快照历史
ALTER TABLE `fabaosi_room_daily_snapshot` 
  ADD INDEX `idx_room_date_deleted` (`room_id`, `snapshot_date`, `deleted`) COMMENT '房间+日期索引',
  ADD INDEX `idx_date_deleted` (`snapshot_date`, `deleted`, `tenant_id`) COMMENT '日期索引';

-- ============================================================
-- 八、课程管理模块索引优化
-- ============================================================

-- 18. fabaosi_course 课程表
-- 问题: 需要status、sort排序索引
ALTER TABLE `fabaosi_course` 
  ADD INDEX `idx_status_sort_deleted` (`status`, `sort`, `deleted`) COMMENT '状态+排序索引',
  ADD INDEX `idx_tenant_deleted` (`tenant_id`, `deleted`) COMMENT '租户+删除标记基础索引';

-- 19. fabaosi_course_study_record 学习记录表
-- 问题: 缺少user_id+course_id组合索引
ALTER TABLE `fabaosi_course_study_record` 
  ADD INDEX `idx_user_course_deleted` (`user_id`, `course_id`, `deleted`) COMMENT '用户+课程索引',
  ADD INDEX `idx_user_deleted` (`user_id`, `deleted`) COMMENT '用户索引',
  ADD INDEX `idx_tenant_deleted` (`tenant_id`, `deleted`) COMMENT '租户+删除标记基础索引';

-- 20. fabaosi_course_view_record 观看记录表
-- 问题: 缺少user_id+course_id组合索引
ALTER TABLE `fabaosi_course_view_record` 
  ADD INDEX `idx_user_course_deleted` (`user_id`, `course_id`, `deleted`) COMMENT '用户+课程索引',
  ADD INDEX `idx_user_deleted` (`user_id`, `deleted`) COMMENT '用户索引';

-- ============================================================
-- 九、财务管理模块索引优化
-- ============================================================

-- 21. fabaosi_finance_info 财务信息表
-- 问题: 需要buddhism_id、buddhism_activity_id索引
ALTER TABLE `fabaosi_finance_info` 
  ADD INDEX `idx_buddhism_deleted` (`buddhism_id`, `deleted`) COMMENT '佛事ID索引',
  ADD INDEX `idx_activity_deleted` (`buddhism_activity_id`, `deleted`) COMMENT '佛事活动ID索引',
  ADD INDEX `idx_tenant_deleted` (`tenant_id`, `deleted`) COMMENT '租户+删除标记基础索引';

-- ============================================================
-- 十、志工招募模块索引优化
-- ============================================================

-- 22. fabaosi_volunteer_recruit 志工招募表
-- 问题: 需要status、sort索引
ALTER TABLE `fabaosi_volunteer_recruit` 
  ADD INDEX `idx_status_sort_deleted` (`status`, `sort`, `deleted`) COMMENT '状态+排序索引',
  ADD INDEX `idx_tenant_deleted` (`tenant_id`, `deleted`) COMMENT '租户+删除标记基础索引';

-- ============================================================
-- 执行建议
-- ============================================================

/*
执行顺序:
1. 先在测试环境执行此脚本
2. 使用 EXPLAIN 分析关键查询的执行计划
3. 验证查询性能是否提升
4. 在业务低峰期在生产环境执行
5. 执行后监控慢查询日志

验证查询示例:

-- 验证床位查询
EXPLAIN SELECT * FROM fabaosi_bed 
WHERE status = 'VACANT' AND deleted = 0 AND tenant_id = 1;

-- 验证入住历史查询
EXPLAIN SELECT * FROM fabaosi_bed_occupancy 
WHERE bed_id = 1 AND status = 0 AND deleted = 0 
ORDER BY check_in_time DESC LIMIT 10;

-- 验证住宿人员查询
EXPLAIN SELECT * FROM fabaosi_resident 
WHERE source_type = 'ACTIVITY' AND status = 'PENDING' AND deleted = 0;

-- 验证表单提交查询
EXPLAIN SELECT * FROM fabaosi_form_submission 
WHERE submitter_user_id = 1 AND status = 0 AND deleted = 0 
ORDER BY submit_time DESC;

-- 验证黑名单检测
EXPLAIN SELECT * FROM fabaosi_blacklist 
WHERE phone = '13689292579' AND biz_type = 'activity' AND deleted = 0;

维护建议:
1. 定期使用 ANALYZE TABLE 更新统计信息
2. 监控索引使用情况,删除未使用的索引
3. 大表考虑分区策略(如form_submission按月分区)
4. 定期清理deleted=1的过期数据
*/

-- ============================================================
-- 数据清理建议(可选执行)
-- ============================================================

/*
-- 清理已删除的过期数据(谨慎执行,建议先备份)

-- 清理床位占用历史记录(已退且超过1年)
DELETE FROM fabaosi_bed_occupancy 
WHERE deleted = 0 AND status = 1 
  AND check_out_time < DATE_SUB(NOW(), INTERVAL 1 YEAR);

-- 清理房间快照(超过3个月)
DELETE FROM fabaosi_room_daily_snapshot 
WHERE deleted = 0 AND snapshot_date < DATE_SUB(CURDATE(), INTERVAL 3 MONTH);

-- 清理过期Token
DELETE FROM fabaosi_app_user_token 
WHERE deleted = 0 AND expires_time < NOW();

注意: 
- 软删除数据(deleted=1)不建议直接物理删除
- 如需清理,建议使用定时任务在业务低峰期执行
- 清理前务必备份数据
*/

-- ============================================================
-- 索引维护命令
-- ============================================================

/*
-- 更新所有表的统计信息(建议每周执行一次)
ANALYZE TABLE fabaosi_bed;
ANALYZE TABLE fabaosi_bed_occupancy;
ANALYZE TABLE fabaosi_resident;
ANALYZE TABLE fabaosi_form_submission;
ANALYZE TABLE fabaosi_app_user;
ANALYZE TABLE fabaosi_activity;

-- 检查表碎片(如果数据量大)
SHOW TABLE STATUS LIKE 'fabaosi_%';

-- 优化表(释放空间,重建索引)
-- 注意: 此操作会锁表,建议在业务低峰期执行
-- OPTIMIZE TABLE fabaosi_bed_occupancy;
-- OPTIMIZE TABLE fabaosi_form_submission;
*/

-- ============================================================
-- 监控建议
-- ============================================================

/*
-- 开启慢查询日志(在my.cnf中配置)
slow_query_log = 1
slow_query_log_file = /var/log/mysql/slow-query.log
long_query_time = 2
log_queries_not_using_indexes = 1

-- 查看慢查询
SELECT * FROM mysql.slow_log ORDER BY start_time DESC LIMIT 20;

-- 查看当前正在执行的查询
SHOW FULL PROCESSLIST;

-- 查看索引使用情况(MySQL 8.0+)
SELECT 
  TABLE_SCHEMA,
  TABLE_NAME,
  INDEX_NAME,
  SEQ_IN_INDEX,
  COLUMN_NAME,
  CARDINALITY
FROM INFORMATION_SCHEMA.STATISTICS
WHERE TABLE_SCHEMA = 'fabaosi'
ORDER BY TABLE_NAME, INDEX_NAME, SEQ_IN_INDEX;
*/

-- ============================================================
-- 完成提示
-- ============================================================

SELECT '索引优化脚本执行完成!' AS message;
SELECT '请使用 EXPLAIN 验证查询性能提升' AS next_step;
SELECT '建议在业务低峰期执行,并监控慢查询日志' AS reminder;
