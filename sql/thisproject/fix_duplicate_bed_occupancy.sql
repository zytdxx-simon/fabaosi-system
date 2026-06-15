-- ============================================
-- 修复床位占用记录脏数据
-- 问题：同一床位存在多条 status=0（活跃）的记录
-- 影响：导致退房时 selectOne() 报错 TooManyResultsException
-- ============================================

-- 1. 查看存在多条活跃记录的床位
SELECT 
    bed_id,
    COUNT(*) as active_count,
    GROUP_CONCAT(id ORDER BY check_in_time DESC) as record_ids
FROM fabaosi_bed_occupancy
WHERE status = 0
GROUP BY bed_id
HAVING COUNT(*) > 1;

-- 2. 清理脏数据：保留最新的活跃记录，其他标记为已退房
-- 注意：执行前请先备份数据！

-- 方案A：使用子查询保留最新记录（推荐）
UPDATE fabaosi_bed_occupancy 
SET status = 1, 
    check_out_time = NOW(),
    remark = CONCAT('系统自动修复：清理重复活跃记录，原ID=', id)
WHERE id IN (
    SELECT id FROM (
        SELECT o1.id
        FROM fabaosi_bed_occupancy o1
        INNER JOIN (
            SELECT bed_id, MAX(id) as max_id
            FROM fabaosi_bed_occupancy
            WHERE status = 0
            GROUP BY bed_id
            HAVING COUNT(*) > 1
        ) o2 ON o1.bed_id = o2.bed_id AND o1.id < o2.max_id
        WHERE o1.status = 0
    ) AS tmp
);

-- 3. 验证修复结果
SELECT 
    bed_id,
    COUNT(*) as active_count
FROM fabaosi_bed_occupancy
WHERE status = 0
GROUP BY bed_id
HAVING COUNT(*) > 1;
-- 应该返回 0 条记录

-- 4. 查看修复的记录
SELECT 
    id,
    bed_id,
    resident_id,
    check_in_time,
    check_out_time,
    status,
    remark
FROM fabaosi_bed_occupancy
WHERE remark LIKE '%系统自动修复：清理重复活跃记录%'
ORDER BY check_out_time DESC;

-- ============================================
-- 预防措施：添加唯一索引（可选）
-- 确保同一床位同时只能有一条活跃记录
-- ============================================

-- 注意：添加前需确保数据已清理，否则会失败
-- ALTER TABLE fabaosi_bed_occupancy 
-- ADD UNIQUE INDEX uk_bed_status_active (bed_id, status) 
-- COMMENT '同一床位只能有一条活跃记录（status=0）';
