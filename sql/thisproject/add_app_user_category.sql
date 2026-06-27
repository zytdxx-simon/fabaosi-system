-- 为 fabaosi_app_user 表添加分类字段（与住宿管理共用数据字典 fabaosi_resident_category）
ALTER TABLE `fabaosi_app_user`
    ADD COLUMN `category` varchar(64) DEFAULT NULL COMMENT '分类（字典：fabaosi_resident_category）' AFTER `buddhist_experience`;
