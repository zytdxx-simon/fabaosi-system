-- 课程表新增讲义附件相关字段
-- lecture_content_type: 讲义内容类型（RICH_TEXT/图文内容, ATTACHMENT/附件）
-- attachment_file: 讲义附件文件URL（PDF格式存储）
-- attachment_name: 讲义附件原始文件名

ALTER TABLE fabaosi_course
    ADD COLUMN lecture_content_type VARCHAR(20) DEFAULT 'RICH_TEXT' COMMENT '讲义内容类型（RICH_TEXT/图文内容, ATTACHMENT/附件）' AFTER course_tag_id,
    ADD COLUMN attachment_file VARCHAR(512) DEFAULT NULL COMMENT '讲义附件文件URL（PDF格式存储）' AFTER lecture_content_type,
    ADD COLUMN attachment_name VARCHAR(255) DEFAULT NULL COMMENT '讲义附件原始文件名' AFTER attachment_file;
