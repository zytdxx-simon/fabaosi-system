-- ============================================
-- 床位表状态和位置字段枚举化迁移脚本
-- 将tinyint类型的status改为varchar字符串枚举值
-- ============================================

-- 0. 先修改position字段的注释
ALTER TABLE fabaosi_bed MODIFY COLUMN position VARCHAR(20) COLLATE utf8mb4_unicode_ci DEFAULT 'DEFAULT' COMMENT '位置：LOWER-下铺 MIDDLE-中铺 UPPER-上铺 DEFAULT-默认';

-- 1. 先添加临时字段用于数据迁移
ALTER TABLE fabaosi_bed ADD COLUMN status_temp VARCHAR(20) COLLATE utf8mb4_unicode_ci DEFAULT 'VACANT' COMMENT '状态（临时）：VACANT-空闲 OCCUPIED-已入住 DISABLED-停用';

-- 2. 将原有tinyint数据转换为字符串枚举
UPDATE fabaosi_bed SET status_temp = 'VACANT' WHERE status = 0;
UPDATE fabaosi_bed SET status_temp = 'OCCUPIED' WHERE status = 1;
UPDATE fabaosi_bed SET status_temp = 'DISABLED' WHERE status = 2;

-- 3. 删除原status字段
ALTER TABLE fabaosi_bed DROP COLUMN status;

-- 4. 重命名临时字段为status
ALTER TABLE fabaosi_bed CHANGE COLUMN status_temp status VARCHAR(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'VACANT' COMMENT '状态：VACANT-空闲 OCCUPIED-已入住 DISABLED-停用';

-- 5. 修改position字段枚举值（已经是varchar，只需更新数据）
UPDATE fabaosi_bed SET position = 'LOWER' WHERE position = '1' OR position = 'lower' COLLATE utf8mb4_unicode_ci;
UPDATE fabaosi_bed SET position = 'MIDDLE' WHERE position = '2' OR position = 'middle' COLLATE utf8mb4_unicode_ci;
UPDATE fabaosi_bed SET position = 'UPPER' WHERE position = '3' OR position = 'upper' COLLATE utf8mb4_unicode_ci;
UPDATE fabaosi_bed SET position = 'DEFAULT' WHERE position = 'default' COLLATE utf8mb4_unicode_ci OR position = '' COLLATE utf8mb4_unicode_ci OR position IS NULL;

-- 6. 验证数据
SELECT id, bed_no, status, position, current_resident_id FROM fabaosi_bed LIMIT 10;

-- ============================================
-- 回滚脚本（如需回滚）
-- ============================================
-- ALTER TABLE fabaosi_bed ADD COLUMN status_temp_tinyint TINYINT NOT NULL DEFAULT 0 COMMENT '状态（回滚用）';
-- UPDATE fabaosi_bed SET status_temp_tinyint = 0 WHERE status = 'VACANT';
-- UPDATE fabaosi_bed SET status_temp_tinyint = 1 WHERE status = 'OCCUPIED';
-- UPDATE fabaosi_bed SET status_temp_tinyint = 2 WHERE status = 'DISABLED';
-- ALTER TABLE fabaosi_bed DROP COLUMN status;
-- ALTER TABLE fabaosi_bed CHANGE COLUMN status_temp_tinyint status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-空闲 1-占用 2-停用';
