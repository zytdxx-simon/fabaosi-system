-- ============================================
-- 添加床位统计字段到每日统计汇总表
-- 用于日历弹层显示床位状态统计
-- ============================================

-- 添加床位统计字段
ALTER TABLE fabaosi_daily_stats_summary 
ADD COLUMN total_beds INT DEFAULT 0 COMMENT '总床位数' AFTER reserved_rooms,
ADD COLUMN occupied_beds INT DEFAULT 0 COMMENT '在住房床位数' AFTER total_beds,
ADD COLUMN dirty_beds INT DEFAULT 0 COMMENT '脏房床位数' AFTER occupied_beds,
ADD COLUMN vacant_beds INT DEFAULT 0 COMMENT '空闲床位数' AFTER dirty_beds,
ADD COLUMN reserved_beds INT DEFAULT 0 COMMENT '已预定床位数' AFTER vacant_beds;

-- 验证字段是否添加成功
SHOW COLUMNS FROM fabaosi_daily_stats_summary LIKE '%_beds';

-- ============================================
-- 说明：
-- 1. 这些字段用于日历弹层显示每天的床位状态统计
-- 2. total_beds: 总床位数（排除停用的）
-- 3. occupied_beds: 状态为OCCUPIED的床位数
-- 4. dirty_beds: 状态为DIRTY的床位数
-- 5. vacant_beds: 状态为VACANT的床位数
-- 6. reserved_beds: 状态为RESERVED的床位数
-- ============================================
