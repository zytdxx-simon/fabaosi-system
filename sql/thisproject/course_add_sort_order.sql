-- 课程表新增排序字段 sort_order
-- 数字越大越靠后，默认为0
ALTER TABLE fabaosi_course ADD COLUMN sort_order INT NOT NULL DEFAULT 0 COMMENT '排序（数字越大越靠后）' AFTER status;
