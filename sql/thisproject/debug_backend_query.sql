-- ============================================
-- 模拟后端Java代码的完整查询逻辑
-- ============================================

-- 第1步: 查询所有VACANT状态的床位 (Java代码第258-261行)
-- 注意：MyBatis-Plus会自动添加 deleted=0 和 tenant_id 条件
SELECT * FROM fabaosi_bed 
WHERE status = 'VACANT' 
  AND deleted = 0;
  -- MyBatis-Plus会自动添加: AND tenant_id = ?

-- 第2步: 查询这些床位对应的房间
SELECT * FROM fabaosi_room 
WHERE id IN (
    SELECT DISTINCT room_id FROM fabaosi_bed WHERE status = 'VACANT' AND deleted = 0
)
AND deleted = 0;

-- 第3步: 完整的性别过滤查询（假设传入gender='WOMAN'）
SELECT 
    b.id AS bed_id,
    b.bed_no,
    b.status,
    r.id AS room_id,
    r.room_no,
    r.gender AS room_gender,
    u.name AS unit_name,
    bu.name AS building_name,
    rt.name AS room_type_name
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
      OR r.gender = 'NOLIMIT' COLLATE utf8mb4_unicode_ci
      OR r.gender = 'WOMAN' COLLATE utf8mb4_unicode_ci
  )
ORDER BY rt.name, bu.name, u.name, r.room_no;

-- ============================================
-- 诊断步骤
-- ============================================

-- 诊断1: 查看当前租户ID
SELECT @@tenant_id;  -- 如果配置了租户变量
-- 或者查看当前登录用户的租户
SELECT DISTINCT tenant_id FROM fabaosi_bed LIMIT 5;

-- 诊断2: 检查床位的tenant_id是否一致
SELECT 
    status,
    tenant_id,
    COUNT(*) AS count
FROM fabaosi_bed
WHERE deleted = 0
GROUP BY status, tenant_id;

-- 诊断3: 检查房间的tenant_id是否与床位一致
SELECT 
    b.tenant_id AS bed_tenant_id,
    r.tenant_id AS room_tenant_id,
    COUNT(*) AS count
FROM fabaosi_bed b
INNER JOIN fabaosi_room r ON b.room_id = r.id
WHERE b.status = 'VACANT' 
  AND b.deleted = 0
GROUP BY b.tenant_id, r.tenant_id;

-- 诊断4: 直接测试性别过滤（替换'WOMAN'为实际值）
SELECT 
    b.id,
    b.bed_no,
    r.room_no,
    r.gender
FROM fabaosi_bed b
INNER JOIN fabaosi_room r ON b.room_id = r.id
WHERE b.status = 'VACANT'
  AND b.deleted = 0
  AND r.deleted = 0
  AND r.gender = 'WOMAN' COLLATE utf8mb4_unicode_ci;
