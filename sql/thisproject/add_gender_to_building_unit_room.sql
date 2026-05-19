-- 为房型、楼栋、单元、房间表添加性别限制字段
-- 性别限制：MAN-男 WOMAN-女 NOLIMIT-不限

-- 1. 为房型表添加gender字段(如果不存在)
ALTER TABLE `fabaosi_room_type` 
MODIFY COLUMN `gender` varchar(20) NOT NULL DEFAULT 'NOLIMIT' COMMENT '性别限制：MAN-男 WOMAN-女 NOLIMIT-不限';

-- 2. 为楼栋表添加gender字段
ALTER TABLE `fabaosi_building` 
ADD COLUMN `gender` varchar(20) NOT NULL DEFAULT 'NOLIMIT' COMMENT '性别限制：MAN-男 WOMAN-女 NOLIMIT-不限' AFTER `name`;

-- 3. 为单元表添加gender字段
ALTER TABLE `fabaosi_unit` 
ADD COLUMN `gender` varchar(20) NOT NULL DEFAULT 'NOLIMIT' COMMENT '性别限制：MAN-男 WOMAN-女 NOLIMIT-不限' AFTER `name`;

-- 4. 为房间表添加gender字段
ALTER TABLE `fabaosi_room` 
ADD COLUMN `gender` varchar(20) NOT NULL DEFAULT 'NOLIMIT' COMMENT '性别限制：MAN-男 WOMAN-女 NOLIMIT-不限' AFTER `room_no`;

-- 5. 更新现有数据：从数字转换为字符串
-- 房型：0->MAN, 1->WOMAN, 2->NOLIMIT
UPDATE `fabaosi_room_type` SET `gender` = 'MAN' WHERE `gender` = '0';
UPDATE `fabaosi_room_type` SET `gender` = 'WOMAN' WHERE `gender` = '1';
UPDATE `fabaosi_room_type` SET `gender` = 'NOLIMIT' WHERE `gender` = '2' OR `gender` NOT IN ('MAN', 'WOMAN', 'NOLIMIT');

-- 楼栋从房型继承
UPDATE `fabaosi_building` b
INNER JOIN `fabaosi_room_type` rt ON b.room_type_id = rt.id
SET b.gender = rt.gender;

-- 单元从楼栋继承
UPDATE `fabaosi_unit` u
INNER JOIN `fabaosi_building` b ON u.building_id = b.id
SET u.gender = b.gender;

-- 房间从单元继承
UPDATE `fabaosi_room` r
INNER JOIN `fabaosi_unit` u ON r.unit_id = u.id
SET r.gender = u.gender;
