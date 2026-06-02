-- ----------------------------
-- 寺院招聘添加 status 字段（启用/停用）
-- ----------------------------
ALTER TABLE `fabaosi_recruitment`
  ADD COLUMN `status` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ENABLE' COMMENT '状态（ENABLE-启用 / DISABLE-停用）' AFTER `form_id`;

-- 给现有数据设置默认值（如果已存在）
UPDATE `fabaosi_recruitment` SET `status` = 'ENABLE' WHERE `status` IS NULL;
