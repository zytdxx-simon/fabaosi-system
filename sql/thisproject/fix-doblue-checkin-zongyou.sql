DELETE FROM fabaosi_bed_occupancy WHERE resident_id = 193;

-- 1b. 删除193的所有订单（含VOIDED和CHECKED_IN）
DELETE FROM fabaosi_checkin_order WHERE resident_name = '宗佑';

-- 1c. 软删除193的住户记录
DELETE FROM fabaosi_resident WHERE id = 193;

-- 1d. 清除所有床位上指向193的关联
UPDATE fabaosi_bed SET status = 'VACANT', current_resident_id = NULL 
WHERE current_resident_id = 193 AND deleted = 0;


-- ============================================
-- 第2步：修复 id=129 的名字空白字符
-- ============================================
UPDATE fabaosi_resident 
SET name = REPLACE(REPLACE(REPLACE(REPLACE(name, 
    CHAR(9), ''),    -- Tab (\t)
    CHAR(10), ''),   -- 换行 (\n)
    CHAR(13), ''),   -- 回车 (\r)
    CHAR(11), '')    -- 竖向Tab (\v)
WHERE id = 129;

-- 第3步：再套一层TRIM去掉首尾可能残留的普通空格

-- 一键清理所有记录的name字段（去除所有控制字符 + 首尾空格）
UPDATE fabaosi_resident
SET name = TRIM(REPLACE(REPLACE(REPLACE(REPLACE(name, 
    CHAR(9), ''), CHAR(10), ''), CHAR(13), ''), CHAR(11), ''))
WHERE deleted = 0
AND name != TRIM(REPLACE(REPLACE(REPLACE(REPLACE(name, 
    CHAR(9), ''), CHAR(10), ''), CHAR(13), ''), CHAR(11), ''));
	

-- 验证修复
SELECT id, name, 
       LENGTH(name) AS byte_len, 
       CHAR_LENGTH(name) AS char_len,
       HEX(name) AS name_hex
FROM fabaosi_resident
WHERE deleted = 0
AND name != REPLACE(REPLACE(REPLACE(REPLACE(TRIM(name), 
    CHAR(9), ''), CHAR(10), ''), CHAR(13), ''), CHAR(11), '');


-----删除所有已作废订单：
DELETE FROM fabaosi_checkin_order WHERE status = 'VOIDED' ;



-- fabaosi_app_user 表增加 id_card 和 age 字段
ALTER TABLE fabaosi_app_user 
ADD COLUMN id_card VARCHAR(18) DEFAULT NULL COMMENT '身份证号' AFTER native_place,
ADD COLUMN age INT DEFAULT NULL COMMENT '年龄' AFTER id_card;



-- 增加 resident_id 字段
ALTER TABLE fabaosi_checkin_order 
ADD COLUMN resident_id BIGINT DEFAULT NULL COMMENT '住户ID（关联fabaosi_resident表）' AFTER resident_name;

-- 为已有数据尝试匹配 resident_id（根据姓名）
UPDATE fabaosi_checkin_order o
INNER JOIN fabaosi_resident r ON o.resident_name = r.name AND r.deleted = 0
SET o.resident_id = r.id
WHERE o.resident_id IS NULL AND o.deleted = 0;