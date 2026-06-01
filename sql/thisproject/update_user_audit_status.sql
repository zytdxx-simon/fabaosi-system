-- =============================================
-- 用户审核状态初始化脚本
-- 作者: 法宝寺
-- 日期: 2026-06-01
-- 说明: 将已有用户的审核状态设置为"已通过"，新用户注册后为"待审核"
-- =============================================

-- 1. 查看所有用户当前的审核状态
SELECT 
    id, 
    name, 
    mobile, 
    status, 
    audit_status,
    register_time,
    last_login_time
FROM fabaosi_app_user
ORDER BY register_time DESC;

-- 2. 统计各审核状态的用户数量
SELECT 
    audit_status AS '审核状态',
    COUNT(*) AS '用户数量'
FROM fabaosi_app_user
GROUP BY audit_status;

-- 3. 将所有老用户（已有用户）的审核状态设置为"已通过"
-- 注意：只更新 audit_status 为 NULL 的用户（老用户）
UPDATE fabaosi_app_user 
SET audit_status = 'APPROVED'
WHERE audit_status IS NULL;

-- 4. 验证更新结果
SELECT 
    audit_status AS '审核状态',
    COUNT(*) AS '用户数量'
FROM fabaosi_app_user
GROUP BY audit_status;

-- 5. 查看已通过的用户列表
SELECT 
    id, 
    name, 
    mobile, 
    status, 
    audit_status,
    register_time
FROM fabaosi_app_user
WHERE audit_status = 'APPROVED'
ORDER BY register_time DESC;

-- 6. 查看待审核的用户列表（新注册的用户）
SELECT 
    id, 
    name, 
    mobile, 
    status, 
    audit_status,
    register_time
FROM fabaosi_app_user
WHERE audit_status = 'PENDING'
ORDER BY register_time DESC;

-- 7. 查看已拒绝的用户列表
SELECT 
    id, 
    name, 
    mobile, 
    status, 
    audit_status,
    register_time
FROM fabaosi_app_user
WHERE audit_status = 'REJECTED'
ORDER BY register_time DESC;

SELECT '✅ 用户审核状态初始化完成！' AS message;
SELECT '老用户已设置为 APPROVED（已通过）状态' AS info;
SELECT '新注册用户将自动设置为 PENDING（待审核）状态' AS info2;
