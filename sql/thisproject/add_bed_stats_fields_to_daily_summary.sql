-- ============================================
-- 添加床位统计字段到每日统计汇总表
-- 用于日历弹层显示床位状态统计（按床位维度）
-- ============================================
-- 创建时间：2026-06-15
-- 说明：在fabaosi_daily_stats_summary表中添加5个床位统计字段
--       用于房间业务管理日历弹层中显示每天的床位状态统计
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
-- 字段说明：
-- total_beds:     总床位数（排除停用状态的床位）
-- occupied_beds:  状态为OCCUPIED的床位数（在住）
-- dirty_beds:     状态为DIRTY的床位数（脏房）
-- vacant_beds:    状态为VACANT的床位数（空闲）
-- reserved_beds:  状态为RESERVED的床位数（已预定）
-- ============================================
-- 使用场景：
-- 房间业务管理 -> 点击"日历"按钮 -> 日历弹层中每个日期格子显示床位统计
-- ============================================
