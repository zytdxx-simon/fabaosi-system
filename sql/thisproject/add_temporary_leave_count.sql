-- ============================================
-- 添加暂时离寺人数字段到每日统计汇总表
-- 日期: 2026-06-27
-- 说明: 支持暂时离寺功能，统计总人数时单独记录暂时离寺人数
-- ============================================

-- 添加暂时离寺人数字段
ALTER TABLE fabaosi_daily_stats_summary 
ADD COLUMN temporary_leave_count INT DEFAULT 0 COMMENT '暂时离寺人数' 
AFTER female_laity_count;
