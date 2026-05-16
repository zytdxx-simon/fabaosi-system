-- 活动表新增字段
-- 执行时间：2026-05-15
-- 说明：为移动端活动列表新样式提供数据支持

ALTER TABLE fabaosi_activity 
ADD COLUMN activity_type VARCHAR(50) COMMENT '活动类型（法会/禅修/文化/公益）',
ADD COLUMN start_time DATETIME COMMENT '活动开始时间',
ADD COLUMN end_time DATETIME COMMENT '活动结束时间',
ADD COLUMN location VARCHAR(200) COMMENT '活动地点',
ADD COLUMN status VARCHAR(50) COMMENT '活动状态（REGISTRATION_OPEN报名中/UPCOMING即将开始/REGISTRATION_CLOSED结束报名）';

-- 为已有数据设置默认值（可选）
-- UPDATE fabaosi_activity SET status = 'REGISTRATION_OPEN' WHERE status IS NULL;
