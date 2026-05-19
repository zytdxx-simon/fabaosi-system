-- ============================================
-- 床位多层级挂载功能 - 数据库改动
-- ============================================
-- 执行时间: 2026-05-18
-- 功能: 床位可挂载在楼栋、单元、房间任意层级
-- ============================================

-- 1. 修改床位表，新增挂载层级字段
-- ============================================
ALTER TABLE `fabaosi_bed` 
ADD COLUMN `parent_type` VARCHAR(20) NOT NULL DEFAULT 'ROOM' COMMENT '挂载层级：BUILDING-楼栋 UNIT-单元 ROOM-房间' AFTER `room_id`,
ADD COLUMN `parent_id` BIGINT NOT NULL DEFAULT 0 COMMENT '挂载层级对应的ID，根据parent_type关联不同表' AFTER `parent_type`;

-- 2. 创建层级节点关系视图（用于路径查询）
-- ============================================
DROP VIEW IF EXISTS `v_bed_parent_path`;

CREATE ALGORITHM=UNDEFINED SQL SECURITY DEFINER VIEW `v_bed_parent_path` AS
SELECT 
    b.id AS bed_id,
    b.bed_no,
    b.parent_type,
    b.parent_id,
    b.status,
    b.room_id,
    -- 楼栋信息
    bu.id AS building_id,
    bu.name AS building_name,
    -- 单元信息
    u.id AS unit_id,
    u.name AS unit_name,
    -- 房间信息
    r.id AS room_id_actual,
    r.room_no,
    -- 房型信息
    rt.id AS room_type_id,
    rt.name AS room_type_name,
    -- 性别（来自房间）
    r.gender AS gender,
    -- 完整路径（动态生成）
    CASE b.parent_type
        WHEN 'ROOM' THEN 
            CONCAT_WS('/', rt.name, bu.name, u.name, r.room_no, b.bed_no)
        WHEN 'UNIT' THEN 
            CONCAT_WS('/', rt.name, bu.name, u.name, b.bed_no)
        WHEN 'BUILDING' THEN 
            CONCAT_WS('/', rt.name, bu.name, b.bed_no)
        ELSE 
            CONCAT_WS('/', rt.name, bu.name, u.name, r.room_no, b.bed_no)
    END AS full_path
FROM fabaosi_bed b
LEFT JOIN fabaosi_room r ON b.parent_type = 'ROOM' AND b.parent_id = r.id
LEFT JOIN fabaosi_unit u ON (b.parent_type = 'UNIT' AND b.parent_id = u.id) OR (b.parent_type = 'ROOM' AND r.unit_id = u.id)
LEFT JOIN fabaosi_building bu ON (b.parent_type = 'BUILDING' AND b.parent_id = bu.id) OR (u.building_id = bu.id) OR (r.unit_id IS NOT NULL AND u.building_id = bu.id)
LEFT JOIN fabaosi_room_type rt ON bu.room_type_id = rt.id
WHERE b.deleted = 0;

-- 3. 创建床位层级节点表（用于树形导航）
-- ============================================
DROP TABLE IF EXISTS `fabaosi_bed_hierarchy`;
CREATE TABLE `fabaosi_bed_hierarchy` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `parent_id` bigint DEFAULT NULL COMMENT '上级节点ID',
  `node_type` varchar(20) NOT NULL COMMENT '节点类型：ROOM_TYPE/BUILDING/UNIT/ROOM/BED',
  `node_name` varchar(100) NOT NULL COMMENT '节点名称',
  `node_id` bigint NOT NULL COMMENT '对应的实体ID（如楼栋ID、单元ID等）',
  `gender` varchar(20) DEFAULT NULL COMMENT '性别限制',
  `parent_ids` varchar(500) DEFAULT NULL COMMENT '祖籍链，如"1,5,8"（用于快速查询路径）',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_node_type` (`node_type`),
  KEY `idx_node_id` (`node_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='床位层级结构表';

-- 4. 迁移现有床位数据：将 parent_id 设置为 room_id
-- ============================================
UPDATE `fabaosi_bed` 
SET `parent_id` = `room_id` 
WHERE `parent_type` = 'ROOM' 
  AND `parent_id` = 0 
  AND `room_id` IS NOT NULL 
  AND `room_id` > 0;

-- 5. 说明：现有床位数据已迁移，parentType='ROOM', parentId=roomId
-- ============================================
-- 新增床位可通过parentType字段选择挂载到：
-- BUILDING（楼栋）/ UNIT（单元）/ ROOM（房间）

-- 6. 验证数据结构
SELECT '=== 床位表结构验证 ===' AS info;
SELECT COLUMN_NAME, COLUMN_TYPE, COLUMN_DEFAULT, COLUMN_COMMENT 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_NAME = 'fabaosi_bed' 
  AND TABLE_SCHEMA = DATABASE()
  AND COLUMN_NAME IN ('parent_type', 'parent_id');