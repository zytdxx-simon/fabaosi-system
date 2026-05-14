-- ============================================================
-- 删除重复的住宿管理菜单
-- 执行前请先查看当前菜单情况，确认要删除的是哪一套
-- ============================================================

-- 1. 查看当前所有住宿管理相关菜单（用于确认要删除的ID）
SELECT 
    m.id AS '菜单ID',
    m.name AS '菜单名称',
    m.permission AS '权限标识',
    m.type AS '类型(1目录2菜单3按钮)',
    m.parent_id AS '父级ID',
    m.create_time AS '创建时间'
FROM `system_menu` m
WHERE m.path = '/accommodation' COLLATE utf8mb4_unicode_ci
   OR m.permission LIKE 'fabaosi:accommodation:%' COLLATE utf8mb4_unicode_ci
   OR m.permission LIKE 'fabaosi:resident:%' COLLATE utf8mb4_unicode_ci
   OR m.permission LIKE 'fabaosi:occupancy:%' COLLATE utf8mb4_unicode_ci
ORDER BY m.type, m.sort, m.create_time, m.id;

-- 2. 查看重复的顶级目录（住宿管理）
SELECT 
    id, name, path, create_time
FROM `system_menu`
WHERE name = '住宿管理' COLLATE utf8mb4_unicode_ci
  AND path = '/accommodation' COLLATE utf8mb4_unicode_ci
  AND `type` = 1
  AND `deleted` = b'0'
ORDER BY create_time;

-- ============================================================
-- 【重要】执行下面的 DELETE 前，请先根据上面的查询结果
-- 将 @duplicate_parent_id 替换为要删除的那套菜单的顶级目录ID（通常是较旧的那个）
-- ============================================================

-- 3. 设置要删除的顶级目录ID（自动选择较旧的那套）
SET @duplicate_parent_id = (
    SELECT id FROM (
        SELECT id 
        FROM `system_menu` 
        WHERE name = '住宿管理' COLLATE utf8mb4_unicode_ci
          AND path = '/accommodation' COLLATE utf8mb4_unicode_ci
          AND `type` = 1
          AND `deleted` = b'0'
        ORDER BY create_time ASC  -- 删除较旧的那套
        LIMIT 1
    ) AS temp
);

-- 4. 删除该顶级目录下的所有按钮权限（3级）
DELETE FROM `system_menu`
WHERE `parent_id` IN (
    SELECT id FROM (
        SELECT id 
        FROM `system_menu` 
        WHERE `parent_id` = @duplicate_parent_id 
          AND `deleted` = b'0'
    ) AS temp
);

-- 5. 删除该顶级目录下的所有子菜单（2级）
DELETE FROM `system_menu`
WHERE `parent_id` = @duplicate_parent_id;

-- 6. 删除该顶级目录本身（1级）
DELETE FROM `system_menu`
WHERE `id` = @duplicate_parent_id;

-- 7. 清理角色权限表中已删除菜单的关联记录
DELETE FROM `system_role_menu`
WHERE `menu_id` = @duplicate_parent_id
   OR `menu_id` IN (
       SELECT id FROM (
           SELECT id 
           FROM `system_menu` 
           WHERE `parent_id` = @duplicate_parent_id
       ) AS temp
   )
   OR `menu_id` IN (
       SELECT id FROM (
           SELECT id 
           FROM `system_menu` 
           WHERE `parent_id` IN (
               SELECT id FROM (
                   SELECT id 
                   FROM `system_menu` 
                   WHERE `parent_id` = @duplicate_parent_id
               ) AS temp2
           )
       ) AS temp3
   );

-- 8. 验证删除结果 - 应该只剩下一套菜单
SELECT 
    m.id AS '菜单ID',
    m.name AS '菜单名称',
    m.permission AS '权限标识',
    CASE m.type 
        WHEN 1 THEN '目录'
        WHEN 2 THEN '菜单'
        WHEN 3 THEN '按钮'
    END AS '类型',
    m.parent_id AS '父级ID'
FROM `system_menu` m
WHERE m.permission LIKE 'fabaosi:accommodation:%' COLLATE utf8mb4_unicode_ci
   OR m.permission LIKE 'fabaosi:resident:%' COLLATE utf8mb4_unicode_ci
   OR m.permission LIKE 'fabaosi:occupancy:%' COLLATE utf8mb4_unicode_ci
   OR m.path = '/accommodation' COLLATE utf8mb4_unicode_ci
ORDER BY m.type, m.sort, m.id;

-- 9. 提示：执行完毕后需要重新登录后台刷新菜单缓存
