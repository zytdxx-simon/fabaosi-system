-- 物资出库表添加存放库房名称字段
ALTER TABLE fabaosi_material_outbound ADD COLUMN warehouse_name VARCHAR(100) DEFAULT NULL COMMENT '存放库房名称' AFTER warehouse_id;
