-- 为已入住(CHECKED_IN)但缺少占用记录的订单补建床位占用记录
-- 直接入住的订单之前没有创建占用记录，导致调换床位等功能无法使用
INSERT INTO fabaosi_bed_occupancy (bed_id, resident_id, check_in_time, check_out_time, status, remark, creator, updater, create_time, update_time)
SELECT 
    co.bed_id,
    0 AS resident_id,
    co.check_in_date AS check_in_time,
    co.expected_check_out_date AS check_out_time,
    0 AS status,  -- ACTIVE (在住)
    CONCAT('补建-订单', co.id) AS remark,
    'backfill' AS creator,
    'backfill' AS updater,
    NOW() AS create_time,
    NOW() AS update_time
FROM fabaosi_checkin_order co
WHERE co.status = 'CHECKED_IN'
  AND co.bed_id IS NOT NULL
  AND co.check_in_date IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM fabaosi_bed_occupancy bo
      WHERE bo.bed_id = co.bed_id
        AND bo.status = 0  -- ACTIVE
  );
