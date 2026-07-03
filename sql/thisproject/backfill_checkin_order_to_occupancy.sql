-- 将已有的 PENDING 状态的入住订单回填到床位占用记录表，以便时间段冲突检测
-- 执行前请确认 fabaosi_bed_occupancy 表已有的 RESERVED 记录不会重复
INSERT INTO fabaosi_bed_occupancy (bed_id, resident_id, check_in_time, check_out_time, status, remark, creator, updater, create_time, update_time)
SELECT 
    bed_id,
    0 AS resident_id,
    check_in_date AS check_in_time,
    expected_check_out_date AS check_out_time,
    3 AS status,  -- RESERVED
    remark,
    'migration' AS creator,
    'migration' AS updater,
    NOW() AS create_time,
    NOW() AS update_time
FROM fabaosi_checkin_order
WHERE status = 'PENDING' 
  AND bed_id IS NOT NULL 
  AND check_in_date IS NOT NULL 
  AND expected_check_out_date IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM fabaosi_bed_occupancy bo
      WHERE bo.bed_id = fabaosi_checkin_order.bed_id
        AND bo.check_in_time = fabaosi_checkin_order.check_in_date
        AND bo.check_out_time = fabaosi_checkin_order.expected_check_out_date
        AND bo.status = 3
  );
