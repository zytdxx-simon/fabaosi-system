-- 住宿人员表增加籍贯字段
ALTER TABLE fabaosi_resident ADD COLUMN native_place VARCHAR(100) DEFAULT NULL COMMENT '籍贯' AFTER nation;

-- 移动端用户表增加籍贯字段
ALTER TABLE fabaosi_app_user ADD COLUMN native_place VARCHAR(100) DEFAULT NULL COMMENT '籍贯' AFTER education;
