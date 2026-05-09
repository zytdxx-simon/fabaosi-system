-- 添加报名状态字段
ALTER TABLE `fabaosi_form_submission` 
ADD COLUMN `status` int NOT NULL DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已拒绝' AFTER `submit_time`;

-- 更新已有记录为已通过状态
UPDATE `fabaosi_form_submission` SET `status` = 1 WHERE `status` = 0;
