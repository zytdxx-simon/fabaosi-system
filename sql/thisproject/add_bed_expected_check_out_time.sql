-- ============================================================
-- 住宿管理模块 - 床位表添加预计离开时间字段
-- ============================================================
ALTER TABLE `fabaosi_bed` ADD COLUMN `expected_check_out_time` datetime DEFAULT NULL COMMENT '预计离开时间' AFTER `current_check_in_time`;
