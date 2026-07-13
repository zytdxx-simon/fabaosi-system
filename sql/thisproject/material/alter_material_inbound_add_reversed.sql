-- 物资入库表添加红冲状态字段
ALTER TABLE fabaosi_material_inbound ADD COLUMN reversed INT DEFAULT 0 COMMENT '是否已红冲（0否 1是）';
