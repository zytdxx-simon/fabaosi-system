-- 修改 fabaosi_resident 表的 source_type 字段类型
-- 从 INT(0-手动 1-报名) 改为 VARCHAR(MANUAL-手动建档 ACTIVITY-活动报名)

ALTER TABLE fabaosi_resident 
MODIFY COLUMN source_type VARCHAR(20) DEFAULT 'MANUAL' COMMENT '来源：MANUAL-手动建档 ACTIVITY-活动报名';

-- 更新已有数据
-- 将 0 转换为 MANUAL
UPDATE fabaosi_resident SET source_type = 'MANUAL' WHERE source_type = 0 OR source_type = '0';

-- 将 1 转换为 ACTIVITY  
UPDATE fabaosi_resident SET source_type = 'ACTIVITY' WHERE source_type = 1 OR source_type = '1';
