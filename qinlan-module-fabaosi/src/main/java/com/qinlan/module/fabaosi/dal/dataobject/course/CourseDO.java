package com.qinlan.module.fabaosi.dal.dataobject.course;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 课程 DO
 *
 * @author fabaosi
 */
@TableName("fabaosi_course")
@KeySequence("fabaosi_course_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 作者
     */
    private String author;

    /**
     * 所属学修班ID
     */
    private Long trainingId;

    /**
     * 课程类型（LECTURE/讲义, AUDIO/音频, VIDEO/视频, ARTICLE/文章）
     */
    private String courseType;

    /**
     * 发布时间
     */
    private LocalDateTime publishTime;

    /**
     * 封面图片URL
     */
    private String coverImage;

    /**
     * 音频文件URL（仅音频类型课程使用）
     */
    private String audioFile;

    /**
     * 课程时长（秒）
     */
    private Integer courseDuration;

    /**
     * 图文内容（富文本）
     */
    private String content;

    /**
     * 点击数
     */
    private Integer clickCount;

    /**
     * 浏览人次
     */
    private Integer viewCount;

    /**
     * 状态（ENABLE-启用 / DISABLE-停用）
     */
    private String status;

    /**
     * 排序（数字越大越靠后，默认0）
     */
    private Integer sortOrder;

    /**
     * 课程标签ID
     */
    private Long courseTagId;

    /**
     * 讲义内容类型（RICH_TEXT/图文内容, ATTACHMENT/附件）
     */
    private String lectureContentType;

    /**
     * 讲义附件文件URL（PDF格式存储）
     */
    private String attachmentFile;

    /**
     * 讲义附件原始文件名
     */
    private String attachmentName;

}
