-- ----------------------------
-- 物资入库表增加分类名称字段（解决列表页所属分类显示问题）
-- ----------------------------
ALTER TABLE `fabaosi_material_inbound`
ADD COLUMN `category_name` varchar(200) DEFAULT NULL COMMENT '分类名称' AFTER `category_id`;

-- ----------------------------
-- 存量数据补齐：根据category_id从物资分类表获取分类名称
-- ----------------------------
UPDATE `fabaosi_material_inbound` t
JOIN `fabaosi_material_category` c ON t.category_id = c.id
SET t.category_name = c.name
WHERE t.category_id IS NOT NULL AND t.category_name IS NULL;
