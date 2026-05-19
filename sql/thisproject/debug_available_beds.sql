-- 排查"没有可用的空闲床位"问题的SQL

-- ============================================
-- 第1步: 查询所有状态为VACANT的床位
-- ============================================
SELECT 
    b.id AS bed_id,
    b.room_id,
    b.bed_no,
    b.status,
    b.position
FROM fabaosi_bed b
WHERE b.status = 'VACANT'
  AND b.deleted = 0
LIMIT 20;

-- ============================================
-- 第2步: 查询这些床位对应的房间信息(包含性别限制)
-- ============================================
SELECT 
    b.id AS bed_id,
    b.bed_no,
    b.status,
    r.id AS room_id,
    r.room_no,
    r.gender AS room_gender
FROM fabaosi_bed b
INNER JOIN fabaosi_room r ON b.room_id = r.id
WHERE b.status = 'VACANT'
  AND b.deleted = 0
  AND r.deleted = 0
LIMIT 20;

-- ============================================
-- 第3步: 完整的层级路径查询(假设申请人性别为WOMAN)
-- ============================================
-- 注意: 请将下方的 'WOMAN' 替换为实际的申请人性别
SELECT 
    b.id AS bed_id,
    b.bed_no,
    b.status,
    r.room_no,
    r.gender AS room_gender,
    u.name AS unit_name,
    bu.name AS building_name,
    rt.name AS room_type_name,
    CONCAT_WS('/', 
        rt.name, 
        bu.name, 
        u.name, 
        r.room_no, 
        b.bed_no
    ) AS full_path
FROM fabaosi_bed b
INNER JOIN fabaosi_room r ON b.room_id = r.id
LEFT JOIN fabaosi_unit u ON r.unit_id = u.id
LEFT JOIN fabaosi_building bu ON u.building_id = bu.id
LEFT JOIN fabaosi_room_type rt ON bu.room_type_id = rt.id
WHERE b.status = 'VACANT'
  AND b.deleted = 0
  AND r.deleted = 0
  AND (
      r.gender IS NULL 
      OR r.gender = 'NOLIMIT' 
      OR r.gender = 'WOMAN'  -- 这里替换为实际申请人性别: MAN 或 WOMAN
  )
ORDER BY rt.name, bu.name, u.name, r.room_no, b.bed_no;

-- ============================================
-- 第4步: 检查"女众居士寮房"下的床位状态
-- ============================================
-- 查看房型为"女众居士寮房"的所有床位及其状态
SELECT 
    rt.name AS room_type_name,
    bu.name AS building_name,
    u.name AS unit_name,
    r.room_no,
    r.gender AS room_gender,
    b.id AS bed_id,
    b.bed_no,
    b.status AS bed_status,
    b.position
FROM fabaosi_room_type rt
INNER JOIN fabaosi_building bu ON rt.id = bu.room_type_id
INNER JOIN fabaosi_unit u ON bu.id = u.building_id
INNER JOIN fabaosi_room r ON u.id = r.unit_id
INNER JOIN fabaosi_bed b ON r.id = b.room_id
WHERE rt.name LIKE '%女众%'
  AND b.deleted = 0
  AND r.deleted = 0
  AND u.deleted = 0
  AND bu.deleted = 0
  AND rt.deleted = 0
ORDER BY r.room_no, b.bed_no;

-- ============================================
-- 第5步: 检查数据库表结构(确认status字段类型)
-- ============================================
DESC fabaosi_bed;

-- ============================================
-- 第6步: 统计各状态的床位数量
-- ============================================
SELECT 
    status,
    COUNT(*) AS count
FROM fabaosi_bed
WHERE deleted = 0
GROUP BY status;
