-- ============================================
-- 修复 gender 字段：将错误的 WOMEN 改为 WOMAN
-- ============================================
-- 说明：数据库中存在错误的 WOMEN（复数）值，需要统一修正为 WOMAN（单数）
-- 执行时间：2026-05-26
-- ============================================

-- 1. 修复 fabaosi_building 表
UPDATE fabaosi_building 
SET gender = 'WOMAN' 
WHERE gender = 'WOMEN' COLLATE utf8mb4_unicode_ci;

-- 2. 修复 fabaosi_unit 表
UPDATE fabaosi_unit 
SET gender = 'WOMAN' 
WHERE gender = 'WOMEN' COLLATE utf8mb4_unicode_ci;

-- 3. 修复 fabaosi_room 表
UPDATE fabaosi_room 
SET gender = 'WOMAN' 
WHERE gender = 'WOMEN' COLLATE utf8mb4_unicode_ci;

-- 4. 修复 fabaosi_room_type 表
UPDATE fabaosi_room_type 
SET gender = 'WOMAN' 
WHERE gender = 'WOMEN' COLLATE utf8mb4_unicode_ci;

-- 5. 修复 fabaosi_bed 表（如果有历史数据）
UPDATE fabaosi_bed 
SET gender = 'WOMAN' 
WHERE gender = 'WOMEN' COLLATE utf8mb4_unicode_ci;

-- ============================================
-- 验证修复结果
-- ============================================
-- 应该返回 0 条记录（表示没有 WOMEN 了）
SELECT 'fabaosi_building' AS table_name, COUNT(*) AS error_count 
FROM fabaosi_building WHERE gender = 'WOMEN' COLLATE utf8mb4_unicode_ci
UNION ALL
SELECT 'fabaosi_unit', COUNT(*) FROM fabaosi_unit WHERE gender = 'WOMEN' COLLATE utf8mb4_unicode_ci
UNION ALL
SELECT 'fabaosi_room', COUNT(*) FROM fabaosi_room WHERE gender = 'WOMEN' COLLATE utf8mb4_unicode_ci
UNION ALL
SELECT 'fabaosi_room_type', COUNT(*) FROM fabaosi_room_type WHERE gender = 'WOMEN' COLLATE utf8mb4_unicode_ci
UNION ALL
SELECT 'fabaosi_bed', COUNT(*) FROM fabaosi_bed WHERE gender = 'WOMEN' COLLATE utf8mb4_unicode_ci;

-- 查看修复后的性别分布
SELECT 'fabaosi_building' AS table_name, gender, COUNT(*) AS count 
FROM fabaosi_building GROUP BY gender
UNION ALL
SELECT 'fabaosi_unit', gender, COUNT(*) FROM fabaosi_unit GROUP BY gender
UNION ALL
SELECT 'fabaosi_room', gender, COUNT(*) FROM fabaosi_room GROUP BY gender
UNION ALL
SELECT 'fabaosi_room_type', gender, COUNT(*) FROM fabaosi_room_type GROUP BY gender
UNION ALL
SELECT 'fabaosi_bed', gender, COUNT(*) FROM fabaosi_bed GROUP BY gender
ORDER BY table_name, gender;
