-- 修复床位表status字段类型：从tinyint改为varchar
-- 执行前请先备份数据库！

-- 1. 检查当前表结构
DESC fabaosi_bed;

-- 2. 将status字段从tinyint改为varchar(20)
-- 注意：如果已有数据是0/1/2，需要先转换为对应的字符串值
ALTER TABLE fabaosi_bed 
MODIFY COLUMN `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'VACANT' COMMENT '状态：VACANT-空闲 OCCUPIED-已入住 DISABLED-停用';

-- 3. 验证修改结果
DESC fabaosi_bed;

-- 4. 查看数据确认
SELECT id, room_id, bed_no, status FROM fabaosi_bed LIMIT 10;
