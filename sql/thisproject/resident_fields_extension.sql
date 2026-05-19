-- 住宿人员档案表字段扩展
-- 执行前请备份数据库

-- 1. 修改gender字段为字符串枚举
ALTER TABLE `fabaosi_resident` 
MODIFY COLUMN `gender` varchar(20) DEFAULT 'WOMAN' COMMENT '性别：MAN-男 WOMAN-女 NOLIMIT-不限';

-- 2. 将现有的数字gender转换为枚举值
UPDATE `fabaosi_resident` SET `gender` = 'MAN' WHERE `gender` = 0 OR `gender` = '0';
UPDATE `fabaosi_resident` SET `gender` = 'WOMAN' WHERE `gender` = 1 OR `gender` = '1';
UPDATE `fabaosi_resident` SET `gender` = 'NOLIMIT' WHERE `gender` IS NULL OR `gender` NOT IN ('0', '1', 'MAN', 'WOMAN');

-- 3. 新增字段
ALTER TABLE `fabaosi_resident` 
ADD COLUMN `register_date` date DEFAULT NULL COMMENT '登记日期' AFTER `remark`,
ADD COLUMN `nation` varchar(50) DEFAULT NULL COMMENT '民族（数据字典）' AFTER `register_date`,
ADD COLUMN `birth_date` date DEFAULT NULL COMMENT '出生日期' AFTER `nation`,
ADD COLUMN `address` varchar(255) DEFAULT NULL COMMENT '地址' AFTER `birth_date`,
ADD COLUMN `id_card_validity` varchar(100) DEFAULT NULL COMMENT '身份证有效期限' AFTER `address`,
ADD COLUMN `fire_seed_collection` varchar(10) DEFAULT '无' COMMENT '收缴火种：有、无' AFTER `id_card_validity`,
ADD COLUMN `live_begin_date` date DEFAULT NULL COMMENT '入驻开始时间' AFTER `fire_seed_collection`,
ADD COLUMN `live_end_date` date DEFAULT NULL COMMENT '入驻离开时间' AFTER `live_begin_date`,
ADD COLUMN `live_room_id` bigint DEFAULT NULL COMMENT '入驻房间ID（床位ID）' AFTER `live_end_date`,
ADD COLUMN `live_room_desc` varchar(500) DEFAULT NULL COMMENT '入驻房间（完整路径描述）' AFTER `live_room_id`,
ADD COLUMN `status` varchar(20) DEFAULT 'PENDING' COMMENT '状态：PENDING-待审核 APPROVED-已通过 REJECTED-已拒绝 CHECKED_IN-已入住 CHECKED_OUT-已离开' AFTER `live_room_desc`;

-- 4. 为现有数据设置默认状态
UPDATE `fabaosi_resident` SET `status` = 'CHECKED_IN' WHERE `current_bed_id` IS NOT NULL;
UPDATE `fabaosi_resident` SET `status` = 'APPROVED' WHERE `current_bed_id` IS NULL AND (`status` = 'PENDING' OR `status` IS NULL);
