-- 确保住宿申请表单(form_type='accommodation')存在，这里假设id=3的表单是住宿表单
-- 如果还没有，需要设置其form_type为'accommodation'
UPDATE fabaosi_form SET form_type = 'accommodation' WHERE id = 3 AND (form_type IS NULL OR form_type = '');
