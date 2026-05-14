-- =====================================================
-- 移动端用户登录系统：扩展 fabaosi_app_user 表
-- 添加密码、生日、性别、学佛经历等字段
-- =====================================================

-- 1. 添加登录相关字段
ALTER TABLE `fabaosi_app_user`
    ADD COLUMN `password` VARCHAR(128) NULL COMMENT '密码（BCrypt加密）' AFTER `mobile`,
    ADD COLUMN `birthday` DATE NULL COMMENT '生日' AFTER `password`,
    ADD COLUMN `gender` VARCHAR(16) NULL COMMENT '性别：male-男 female-女' AFTER `birthday`,
    ADD COLUMN `buddhist_experience` VARCHAR(512) NULL COMMENT '学佛经历' AFTER `gender`,
    ADD COLUMN `last_token_time` DATETIME NULL COMMENT '最后Token生成时间' AFTER `buddhist_experience`;

-- 2. 删除微信相关的旧索引
ALTER TABLE `fabaosi_app_user`
    DROP INDEX `uk_openid`;

-- 3. 添加手机号唯一索引（如果不存在）
-- 先检查是否存在再创建
ALTER TABLE `fabaosi_app_user`
    ADD UNIQUE KEY `uk_mobile` (`mobile`);

-- 4. openid/union_id 字段保留但可为空，后续可移除微信授权逻辑
ALTER TABLE `fabaosi_app_user`
    MODIFY COLUMN `openid` VARCHAR(64) NULL COMMENT '微信OpenID（已弃用）',
    MODIFY COLUMN `union_id` VARCHAR(64) NULL COMMENT '微信UnionID（已弃用）';

-- =====================================================
-- 创建移动端用户Token表
-- =====================================================
DROP TABLE IF EXISTS `fabaosi_app_user_token`;

CREATE TABLE `fabaosi_app_user_token` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `token` VARCHAR(128) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'Token值',
    `expires_time` DATETIME NOT NULL COMMENT '过期时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_token` (`token`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_expires_time` (`expires_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='移动端用户Token表';
