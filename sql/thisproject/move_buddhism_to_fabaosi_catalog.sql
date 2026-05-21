-- 将佛事发布和财务信息菜单移动到"佛事管理"目录下
-- 适用于：fabaosi_buddhism_finance_menu.sql 执行后，将子菜单迁移到佛事管理

-- 查找"佛事管理"目录ID
SET @buddhism_catalog_id := (
    SELECT id FROM system_menu
    WHERE deleted = b'0' AND parent_id = 0 AND name = '佛事管理'
    LIMIT 1
);

-- 更新"佛事发布"菜单的父级为"佛事管理"
UPDATE system_menu
SET parent_id = @buddhism_catalog_id,
    update_time = NOW()
WHERE deleted = b'0'
  AND name = '佛事发布'
  AND type = 2;

-- 更新"财务信息"菜单的父级为"佛事管理"
UPDATE system_menu
SET parent_id = @buddhism_catalog_id,
    update_time = NOW()
WHERE deleted = b'0'
  AND name = '财务信息'
  AND type = 2;

-- 验证结果
SELECT id, name, parent_id,
       (SELECT name FROM system_menu WHERE id = parent_id) AS parent_name
FROM system_menu
WHERE deleted = b'0'
  AND name IN ('佛事发布', '财务信息', '佛事管理')
ORDER BY id;