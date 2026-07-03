-- 修改 order_no 字段允许为空（因为代码改为插入后用自增ID回填）
ALTER TABLE `fabaosi_checkin_order` MODIFY COLUMN `order_no` varchar(32) DEFAULT NULL COMMENT '订单号（使用数据库自增ID）';
