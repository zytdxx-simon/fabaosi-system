-- 为 fabaosi_app_user 表添加审核状态字段

ALTER TABLE `fabaosi_app_user`
ADD COLUMN `audit_status` VARCHAR(20) NULL DEFAULT 'PENDING' COMMENT '审核状态：PENDING-待审核 APPROVED-已通过 REJECTED-已拒绝' AFTER `status`;

-- 更新已有用户的审核状态为已通过（假设已注册用户都是合法的）
UPDATE `fabaosi_app_user` SET `audit_status` = 'APPROVED' WHERE `audit_status` = 'PENDING' AND `register_time` < NOW();
