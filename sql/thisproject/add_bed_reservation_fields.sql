-- ============================================
-- 添加床位预定相关字段
-- 日期: 2026-06-27
-- 说明: 支持房屋预定功能，记录预定住户姓名和预计入住时间
-- ============================================

-- 添加预计入住时间字段
ALTER TABLE fabaosi_bed 
ADD COLUMN expected_check_in_time DATETIME DEFAULT NULL COMMENT '预计入住时间（预定时设置）' 
AFTER expected_check_out_time;

-- 添加预定住户姓名字段
ALTER TABLE fabaosi_bed 
ADD COLUMN reserved_resident_name VARCHAR(100) DEFAULT NULL COMMENT '预定住户姓名（预定时设置）' 
AFTER expected_check_in_time;
