-- 物资出库表增加采购单价字段
ALTER TABLE fabaosi_material_outbound ADD COLUMN purchase_price DECIMAL(10,2) DEFAULT NULL COMMENT '采购单价（元）' AFTER sale_price;
