-- ============================================
-- 床位 parent_id 数据修复脚本
-- 执行时间: 2026-05-18
-- 问题1：fabaosi_bed表中parent_id全为0
-- 问题2：西一尽头(男众)下的单元和房间被误删
-- 问题3：性别字段大小写不一致(woman vs WOMEN)
-- ============================================

-- 1. 修复 ROOM 层级的床位：parent_id = room_id
UPDATE `fabaosi_bed` 
SET `parent_id` = `room_id` 
WHERE `parent_type` = 'ROOM' 
  AND `parent_id` = 0 
  AND `room_id` IS NOT NULL 
  AND `room_id` > 0;

-- 2. 修复 BUILDING 层级的床位：parent_id = 对应的楼栋ID
--    通过 room_id 推断（旧数据 room_id 恰好对应楼栋ID）
UPDATE `fabaosi_bed` 
SET `parent_id` = `room_id` 
WHERE `parent_type` = 'BUILDING' 
  AND `parent_id` = 0 
  AND `room_id` IS NOT NULL 
  AND `room_id` > 0
  AND EXISTS (SELECT 1 FROM `fabaosi_building` WHERE id = `fabaosi_bed`.`room_id` AND deleted = 0);

-- 3. 修复 UNIT 层级的床位：parent_id = 对应的单元ID
UPDATE `fabaosi_bed` 
SET `parent_id` = `room_id` 
WHERE `parent_type` = 'UNIT' 
  AND `parent_id` = 0 
  AND `room_id` IS NOT NULL 
  AND `room_id` > 0
  AND EXISTS (SELECT 1 FROM `fabaosi_unit` WHERE id = `fabaosi_bed`.`room_id` AND deleted = 0);

-- 4. 恢复西一尽头被误删的单元和房间
UPDATE `fabaosi_unit` SET `deleted` = 0 WHERE `building_id` = 4 AND `deleted` = 1;
UPDATE `fabaosi_room` SET `deleted` = 0 WHERE `unit_id` IN (SELECT id FROM `fabaosi_unit` WHERE `building_id` = 4);

-- 5. 统一性别字段为大写（修复大小写不一致）
UPDATE `fabaosi_room_type` SET `gender` = 'WOMEN' WHERE `gender` = 'woman';
UPDATE `fabaosi_building` SET `gender` = 'WOMEN' WHERE `gender` = 'woman' AND `id` != 4;
UPDATE `fabaosi_unit` SET `gender` = 'WOMEN' WHERE `gender` = 'woman';
UPDATE `fabaosi_room` SET `gender` = 'WOMEN' WHERE `gender` = 'woman';

-- 6. 验证修复结果
SELECT '=== 修复后床位数据 ===' AS info;
SELECT 
    b.id, b.bed_no, b.parent_type, b.parent_id, b.room_id,
    CASE WHEN b.parent_type = 'ROOM' THEN (SELECT room_no FROM fabaosi_room WHERE id = b.parent_id)
         WHEN b.parent_type = 'BUILDING' THEN (SELECT name FROM fabaosi_building WHERE id = b.parent_id)
         WHEN b.parent_type = 'UNIT' THEN (SELECT name FROM fabaosi_unit WHERE id = b.parent_id)
    END AS location
FROM fabaosi_bed b
WHERE b.deleted = 0
ORDER BY b.parent_type, b.parent_id, b.sort;

-- 7. 验证西一尽头的单元和房间恢复
SELECT '=== 西一尽头(楼栋4)子节点 ===' AS info;
SELECT 'unit' as type, id, name, deleted FROM fabaosi_unit WHERE building_id = 4
UNION ALL
SELECT 'room' as type, id, room_no as name, deleted FROM fabaosi_room WHERE unit_id IN (SELECT id FROM fabaosi_unit WHERE building_id = 4);