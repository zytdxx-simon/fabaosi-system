-- ============================================================
-- 住宿管理模块 - 完整菜单与权限初始化
-- 包含：顶级目录 + 3个子菜单 + 按钮权限 + super_admin角色赋权
-- 执行前请确保 system_role 表中存在 role_code='super_admin' 的角色
-- ============================================================

-- 1. 创建顶级目录：住宿管理
INSERT INTO `system_menu`(`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('住宿管理', '', 1, 50, 0, '/accommodation', 'ep:house', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

SET @parent_id = LAST_INSERT_ID();

-- 2. 子菜单：房间床位管理
INSERT INTO `system_menu`(`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('房间床位管理', 'fabaosi:accommodation:query', 2, 1, @parent_id, 'index', 'ep:grid', 'fabaosi/accommodation/index', 'AccommodationIndex', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @bed_menu = LAST_INSERT_ID();

-- 房间床位管理 - 按钮权限
INSERT INTO `system_menu`(`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('住宿-类型管理', 'fabaosi:accommodation:room-type:manage', 3, 1, @bed_menu, '', '', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('住宿-楼栋管理', 'fabaosi:accommodation:building:manage', 3, 2, @bed_menu, '', '', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('住宿-单元管理', 'fabaosi:accommodation:unit:manage', 3, 3, @bed_menu, '', '', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('住宿-房间管理', 'fabaosi:accommodation:room:manage', 3, 4, @bed_menu, '', '', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('住宿-床位管理', 'fabaosi:accommodation:bed:manage', 3, 5, @bed_menu, '', '', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('住宿-办理入住', 'fabaosi:accommodation:bed:check-in', 3, 6, @bed_menu, '', '', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('住宿-办理退房', 'fabaosi:accommodation:bed:check-out', 3, 7, @bed_menu, '', '', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 3. 子菜单：住宿人员档案
INSERT INTO `system_menu`(`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('住宿人员档案', 'fabaosi:resident:query', 2, 2, @parent_id, 'resident', 'ep:user', 'fabaosi/accommodation/ResidentManage', 'ResidentManage', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @res_menu = LAST_INSERT_ID();

-- 住宿人员档案 - 按钮权限
INSERT INTO `system_menu`(`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('住宿人员-新增', 'fabaosi:resident:create', 3, 1, @res_menu, '', '', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('住宿人员-修改', 'fabaosi:resident:update', 3, 2, @res_menu, '', '', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('住宿人员-删除', 'fabaosi:resident:delete', 3, 3, @res_menu, '', '', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('住宿人员-导出', 'fabaosi:resident:export', 3, 4, @res_menu, '', '', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 4. 子菜单：入住历史
INSERT INTO `system_menu`(`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('入住历史', 'fabaosi:occupancy:query', 2, 3, @parent_id, 'occupancy', 'ep:list', 'fabaosi/accommodation/OccupancyHistory', 'OccupancyHistory', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @occ_menu = LAST_INSERT_ID();

-- 入住历史 - 按钮权限
INSERT INTO `system_menu`(`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('入住历史-导出', 'fabaosi:occupancy:export', 3, 1, @occ_menu, '', '', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 5. 子菜单：住宿审核
INSERT INTO `system_menu`(`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('住宿审核', 'fabaosi:accommodation:audit:query', 2, 4, @parent_id, 'audit', 'ep:document-checked', 'fabaosi/accommodation/AccommodationAudit', 'AccommodationAudit', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @audit_menu = LAST_INSERT_ID();

-- 住宿审核 - 按钮权限
INSERT INTO `system_menu`(`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('住宿审核-查看', 'fabaosi:accommodation:audit:query', 3, 1, @audit_menu, '', '', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('住宿审核-审核', 'fabaosi:accommodation:audit:audit', 3, 2, @audit_menu, '', '', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 6. 查找 super_admin 角色 ID
SELECT id INTO @super_admin_role_id 
FROM `system_role` 
WHERE `code` = 'super_admin' COLLATE utf8mb4_unicode_ci 
  AND `deleted` = b'0' 
LIMIT 1;

-- 7. 给 super_admin 角色分配所有住宿管理菜单权限
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT @super_admin_role_id, m.id, '1', NOW(), '1', NOW(), b'0', 1
FROM `system_menu` m
WHERE (m.permission LIKE 'fabaosi:accommodation:%' COLLATE utf8mb4_unicode_ci
   OR m.permission LIKE 'fabaosi:resident:%' COLLATE utf8mb4_unicode_ci
   OR m.permission LIKE 'fabaosi:occupancy:%' COLLATE utf8mb4_unicode_ci
   OR m.path = '/accommodation' COLLATE utf8mb4_unicode_ci)
  AND m.deleted = b'0'
  AND NOT EXISTS (
      SELECT 1 
      FROM `system_role_menu` rm 
      WHERE rm.role_id = @super_admin_role_id 
        AND rm.menu_id = m.id 
        AND rm.deleted = b'0'
  );

-- 8. 验证结果 - 显示创建的菜单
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

-- 9. 验证权限分配
SELECT 
    r.name AS '角色名称',
    r.code AS '角色编码',
    COUNT(rm.menu_id) AS '分配的菜单数量'
FROM `system_role` r
LEFT JOIN `system_role_menu` rm ON r.id = rm.role_id AND rm.deleted = b'0'
WHERE r.code = 'super_admin' COLLATE utf8mb4_unicode_ci
  AND r.deleted = b'0'
GROUP BY r.id, r.name, r.code;
