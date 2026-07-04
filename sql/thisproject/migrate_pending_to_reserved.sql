-- =====================================================
-- 迁移脚本：checkin_order 订单状态 PENDING → RESERVED
-- 执行时间：2026-07-03
-- 说明：将订单状态从 PENDING（待入住）统一更名为 RESERVED（已预定），
--       语义更明确，与 bed_occupancy.status=3(已预定) 保持一致。
-- =====================================================

-- 1. 更新 fabaosi_checkin_order 表中所有 PENDING 状态为 RESERVED
UPDATE fabaosi_checkin_order
SET status = 'RESERVED'
WHERE status = 'PENDING';

-- 2. 验证更新结果
SELECT status, COUNT(*) AS cnt
FROM fabaosi_checkin_order
GROUP BY status;

-- 3.（可选）审核通过时创建的 bed_occupancy 记录，
--    如果之前写入的是 status=0（在住），应修正为 status=3（已预定）。
--    注意：仅修正那些「对应订单最终状态为已退房之前」的预定记录，
--    即 bed_occupancy 当前仍是 status=0 但订单已退房的情况需要人工核对。
--    此处仅做提示，不自动执行：
-- UPDATE fabaosi_bed_occupancy
-- SET status = 3
-- WHERE status = 0
--   AND bed_id IN (SELECT bed_id FROM fabaosi_checkin_order WHERE status = 'RESERVED');
