-- 课程合集表
CREATE TABLE IF NOT EXISTS fabaosi_course_collection (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '合集ID',
  name VARCHAR(100) NOT NULL COMMENT '合集名称',
  cover_image VARCHAR(500) DEFAULT NULL COMMENT '封面图片URL',
  description VARCHAR(500) DEFAULT NULL COMMENT '介绍',
  training_id BIGINT DEFAULT NULL COMMENT '所属学修班ID',
  creator VARCHAR(64) DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  INDEX idx_training_id (training_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程合集表';

-- 课程合集-课程关联表
CREATE TABLE IF NOT EXISTS fabaosi_course_collection_course (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '关联ID',
  collection_id BIGINT NOT NULL COMMENT '合集ID',
  course_id BIGINT NOT NULL COMMENT '课程ID',
  sort_order INT DEFAULT 0 COMMENT '排序（数字越小越靠前）',
  creator VARCHAR(64) DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  INDEX idx_collection_id (collection_id),
  INDEX idx_course_id (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程合集-课程关联表';
