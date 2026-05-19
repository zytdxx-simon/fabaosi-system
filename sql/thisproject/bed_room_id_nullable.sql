-- ============================================
-- 床位多层级挂载 - room_id字段改为可空
-- ============================================
-- 执行时间: 2026-05-18
-- 功能: 支持床位挂载到楼栋、单元、房间任意层级
--       当parentType不是ROOM时，room_id可以为NULL
-- ============================================

-- 修改room_id字段为可空
ALTER TABLE `fabaosi_bed` 
MODIFY COLUMN `room_id` BIGINT DEFAULT NULL COMMENT '房间ID（仅当parent_type=ROOM时填写）';

-- 验证修改结果
SELECT '=== fabaosi_bed表结构验证 ===' AS info;
SELECT COLUMN_NAME, IS_NULLABLE, COLUMN_DEFAULT, COLUMN_COMMENT 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_NAME = 'fabaosi_bed' 
  AND TABLE_SCHEMA = DATABASE()
  AND COLUMN_NAME IN ('room_id', 'parent_type', 'parent_id');
