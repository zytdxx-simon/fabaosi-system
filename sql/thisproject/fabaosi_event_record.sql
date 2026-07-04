-- ----------------------------
-- 大事记录表   
-- ----------------------------
DROP TABLE IF EXISTS `fabaosi_event_record`;
CREATE TABLE `fabaosi_event_record` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录编号',
    `event_date` date NOT NULL COMMENT '日期',
    `weekday` varchar(10) DEFAULT NULL COMMENT '星期',
    `week_number` int DEFAULT NULL COMMENT '第几周',
    `event_type` varchar(50) NOT NULL COMMENT '事务类型',
    `content` varchar(2000) NOT NULL COMMENT '记录内容',
    `tags` varchar(1000) DEFAULT NULL COMMENT '标签（JSON数组）',
    `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态（0正常 1停用）',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `idx_event_date` (`event_date`),
    KEY `idx_event_type` (`event_type`),
    KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='大事记录表';

-- ----------------------------
-- 大事记录 - 事务类型数据字典
-- ----------------------------
INSERT INTO system_dict_type (name, type, status, remark, creator, create_time, updater, update_time, deleted)
VALUES ('事务类型', 'fabaosi_event_type', 0, '大事记录模块-事务类型选项', 'admin', NOW(), 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    remark = VALUES(remark),
    updater = VALUES(updater),
    update_time = NOW();

-- 插入默认事务类型
INSERT INTO system_dict_data (sort, label, value, dict_type, status, color_type, css_class, remark, creator, create_time, updater, update_time, deleted)
VALUES 
(1, '正常学修', '正常学修', 'fabaosi_event_type', 0, 'primary', '', '正常学修', 'admin', NOW(), 'admin', NOW(), 0),
(2, '今日放香', '今日放香', 'fabaosi_event_type', 0, 'success', '', '今日放香', 'admin', NOW(), 'admin', NOW(), 0),
(3, '出坡', '出坡', 'fabaosi_event_type', 0, 'warning', '', '出坡', 'admin', NOW(), 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE 
    sort = VALUES(sort),
    label = VALUES(label),
    updater = VALUES(updater),
    update_time = NOW();
