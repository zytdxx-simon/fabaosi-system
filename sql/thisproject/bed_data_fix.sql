-- ============================================
-- 床位数据修复脚本（精简版）
-- 执行时间: 2026-05-18
-- 问题分析：
-- 1. dump文件中fabaosi_bed表没有INSERT数据（只有表结构）
-- 2. 性别字段存在大小写不一致问题：女众=woman, 男众=man
-- ============================================

-- 1. 先检查当前床位数据
SELECT '=== 当前床位数据 ===' AS info;
SELECT * FROM fabaosi_bed WHERE deleted = 0;

-- 2. 为女众居士寮房创建床位（parent_type=ROOM）
-- 女众居士楼一楼(id=1)的单元：
--   西一3(id=1) -> 1号房间(id=1)
--   西一5(id=2) -> 1号房间(id=2)
--   西一6(id=3) -> 1号房间(id=4)
-- 女众正觉楼(id=3)的单元：
--   整个单元(id=5) -> 101(id=5), 201(id=6)

INSERT INTO `fabaosi_bed` (`room_id`, `parent_type`, `parent_id`, `bed_no`, `position`, `status`, `sort`, `tenant_id`) VALUES
-- 房间1的床位（unit 1）
(1, 'ROOM', 1, 'A床', 'DEFAULT', 'VACANT', 1, 1),
(1, 'ROOM', 1, 'B床', 'DEFAULT', 'VACANT', 2, 1),
-- 房间2的床位（unit 2）
(2, 'ROOM', 2, 'A床', 'DEFAULT', 'VACANT', 1, 1),
(2, 'ROOM', 2, 'B床', 'DEFAULT', 'VACANT', 2, 1),
-- 房间4的床位（unit 3）
(4, 'ROOM', 3, 'A床', 'DEFAULT', 'VACANT', 1, 1),
(4, 'ROOM', 3, 'B床', 'DEFAULT', 'VACANT', 2, 1),
-- 房间5的床位（unit 5）
(5, 'ROOM', 5, '101A', 'DEFAULT', 'VACANT', 1, 1),
(5, 'ROOM', 5, '101B', 'DEFAULT', 'VACANT', 2, 1),
(5, 'ROOM', 5, '201A', 'DEFAULT', 'VACANT', 3, 1),
(5, 'ROOM', 5, '201B', 'DEFAULT', 'VACANT', 4, 1);

-- 3. 为男众居士寮房的楼栋创建床位（parent_type=BUILDING）
-- 西一尽头(id=4)直接挂载床位
INSERT INTO `fabaosi_bed` (`room_id`, `parent_type`, `parent_id`, `bed_no`, `position`, `status`, `sort`, `tenant_id`) VALUES
(NULL, 'BUILDING', 4, '1号床', 'DEFAULT', 'VACANT', 1, 1),
(NULL, 'BUILDING', 4, '2号床', 'DEFAULT', 'VACANT', 2, 1),
(NULL, 'BUILDING', 4, '3号床', 'DEFAULT', 'VACANT', 3, 1);

-- 4. 统一性别字段为大写（修复大小写不一致）
-- 后端代码使用大小写不敏感比较，所以只要统一就可以
UPDATE `fabaosi_room_type` SET `gender` = UPPER(`gender`) WHERE `gender` = 'woman';
UPDATE `fabaosi_building` SET `gender` = UPPER(`gender`) WHERE `gender` = 'woman';
UPDATE `fabaosi_unit` SET `gender` = UPPER(`gender`) WHERE `gender` = 'woman';
UPDATE `fabaosi_room` SET `gender` = UPPER(`gender`) WHERE `gender` = 'woman';

-- 5. 验证修复结果
SELECT '=== 床位数据验证 ===' AS info;
SELECT b.id, b.bed_no, b.parent_type, b.parent_id, b.room_id, 
       CASE WHEN b.parent_type = 'ROOM' THEN (SELECT room_no FROM fabaosi_room WHERE id = b.parent_id)
            WHEN b.parent_type = 'BUILDING' THEN (SELECT name FROM fabaosi_building WHERE id = b.parent_id)
            WHEN b.parent_type = 'UNIT' THEN (SELECT name FROM fabaosi_unit WHERE id = b.parent_id)
       END as location
FROM fabaosi_bed b WHERE b.deleted = 0;

SELECT '=== 性别字段验证 ===' AS info;
SELECT 'room_type' as tbl, id, name, gender FROM fabaosi_room_type WHERE deleted = 0
UNION ALL SELECT 'building' as tbl, id, name, gender FROM fabaosi_building WHERE deleted = 0
UNION ALL SELECT 'unit' as tbl, id, name, gender FROM fabaosi_unit WHERE deleted = 0
UNION ALL SELECT 'room' as tbl, id, room_no as name, gender FROM fabaosi_room WHERE deleted = 0;