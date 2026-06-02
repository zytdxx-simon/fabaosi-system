-- =============================================
-- 信息上报表单审核功能 - 数据库变更 SQL
-- 作者: 法宝寺
-- 日期: 2026-06-02
-- 说明: 
--   1. 添加 remark 字段用于存储处理备注
--   2. 添加 biz_type 索引优化查询
-- =============================================

-- 1. 添加 remark 字段
ALTER TABLE fabaosi_form_submission 
ADD COLUMN remark VARCHAR(500) DEFAULT NULL COMMENT '处理备注' AFTER status;

-- 2. 确保 biz_type 索引存在（优化按业务类型查询）
-- 如果索引已存在请忽略
CREATE INDEX idx_biz_type ON fabaosi_form_submission (biz_type);

-- 查询确认
SELECT '数据库变更完成' AS message;
DESC fabaosi_form_submission;
