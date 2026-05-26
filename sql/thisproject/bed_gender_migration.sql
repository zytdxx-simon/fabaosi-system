-- ====================================================
-- 床位性别冗余字段迁移脚本
-- 目的：在床位表增加gender字段，避免多表JOIN查询性别
-- ====================================================

-- 1. 新增gender字段
ALTER TABLE fabaosi_bed 
ADD COLUMN gender VARCHAR(20) DEFAULT NULL COMMENT '性别限制：MAN-男 WOMAN-女 NOLIMIT-不限';

-- 2. 初始化数据：从挂载节点继承性别

-- 2.1 从房间继承性别（parent_type='ROOM'）
UPDATE fabaosi_bed b
INNER JOIN fabaosi_room r ON b.parent_id = r.id
SET b.gender = r.gender
WHERE b.parent_type = 'ROOM' AND r.gender IS NOT NULL;

-- 2.2 从单元继承性别（parent_type='UNIT'）
UPDATE fabaosi_bed b
INNER JOIN fabaosi_unit u ON b.parent_id = u.id
SET b.gender = u.gender
WHERE b.parent_type = 'UNIT' AND u.gender IS NOT NULL;

-- 2.3 从楼栋继承性别（parent_type='BUILDING'）
UPDATE fabaosi_bed b
INNER JOIN fabaosi_building bld ON b.parent_id = bld.id
SET b.gender = bld.gender
WHERE b.parent_type = 'BUILDING' AND bld.gender IS NOT NULL;

-- 3. 单元层级继承：如果单元没有性别，继承自楼栋
UPDATE fabaosi_bed b
INNER JOIN fabaosi_unit u ON b.parent_id = u.id
INNER JOIN fabaosi_building bld ON u.building_id = bld.id
SET b.gender = bld.gender
WHERE b.parent_type = 'UNIT' 
  AND b.gender IS NULL 
  AND u.gender IS NULL 
  AND bld.gender IS NOT NULL;

-- 4. 房间层级向上继承：如果房间没有性别，继承单元；如果单元也没有，继承楼栋
-- 4.1 从单元继承（房间性别为空）
UPDATE fabaosi_bed b
INNER JOIN fabaosi_room r ON b.parent_id = r.id
INNER JOIN fabaosi_unit u ON r.unit_id = u.id
SET b.gender = u.gender
WHERE b.parent_type = 'ROOM' 
  AND b.gender IS NULL 
  AND r.gender IS NULL 
  AND u.gender IS NOT NULL;

-- 4.2 从楼栋继承（房间和单元性别都为空）
UPDATE fabaosi_bed b
INNER JOIN fabaosi_room r ON b.parent_id = r.id
INNER JOIN fabaosi_unit u ON r.unit_id = u.id
INNER JOIN fabaosi_building bld ON u.building_id = bld.id
SET b.gender = bld.gender
WHERE b.parent_type = 'ROOM' 
  AND b.gender IS NULL 
  AND r.gender IS NULL 
  AND u.gender IS NULL 
  AND bld.gender IS NOT NULL;

-- 5. 验证数据
SELECT 
    COUNT(*) as total_beds,
    SUM(CASE WHEN gender = 'MAN' THEN 1 ELSE 0 END) as male_beds,
    SUM(CASE WHEN gender = 'WOMAN' THEN 1 ELSE 0 END) as female_beds,
    SUM(CASE WHEN gender = 'NOLIMIT' THEN 1 ELSE 0 END) as nolimit_beds,
    SUM(CASE WHEN gender IS NULL THEN 1 ELSE 0 END) as unset_beds
FROM fabaosi_bed;
