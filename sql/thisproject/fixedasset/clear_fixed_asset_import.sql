-- =============================================
-- 清除所有导入的固定资产数据
-- 包括：资产内容、部门、地点、变更记录
-- 执行前请确认！数据清除后不可恢复！
-- =============================================

-- 1. 先清除固定资产变更记录（子表，依赖资产ID）
DELETE FROM `fabaosi_fixed_asset_change`;

-- 2. 清除固定资产主表数据
DELETE FROM `fabaosi_fixed_asset`;

-- 3. 清除固定资产地点分类
DELETE FROM `fabaosi_fixed_asset_location`;

-- 4. 清除固定资产部门
DELETE FROM `fabaosi_fixed_asset_dept`;

-- 验证清除结果
SELECT 'fabaosi_fixed_asset' AS table_name, COUNT(*) AS remaining_rows FROM `fabaosi_fixed_asset`
UNION ALL
SELECT 'fabaosi_fixed_asset_dept', COUNT(*) FROM `fabaosi_fixed_asset_dept`
UNION ALL
SELECT 'fabaosi_fixed_asset_location', COUNT(*) FROM `fabaosi_fixed_asset_location`
UNION ALL
SELECT 'fabaosi_fixed_asset_change', COUNT(*) FROM `fabaosi_fixed_asset_change`;
