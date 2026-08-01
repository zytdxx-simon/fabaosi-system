package com.qinlan.module.fabaosi.controller.app.course.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "移动端 - 课程 Response VO")
@Data
public class AppCourseRespVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "作者")
    private String author;

    @Schema(description = "所属学修班ID")
    private Long trainingId;

    @Schema(description = "所属学修班名称")
    private String trainingName;

    @Schema(description = "课程类型")
    private String courseType;

    @Schema(description = "发布时间")
    private LocalDateTime publishTime;

    @Schema(description = "封面图片URL")
    private String coverImage;

    @Schema(description = "音频文件URL")
    private String audioFile;

    @Schema(description = "课程时长（秒）")
    private Integer courseDuration;

    @Schema(description = "图文内容（富文本）")
    private String content;

    @Schema(description = "点击数")
    private Integer clickCount;

    @Schema(description = "浏览人次")
    private Integer viewCount;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "排序（数字越大越靠后）")
    private Integer sortOrder;

    @Schema(description = "课程标签ID")
    private Long courseTagId;

    @Schema(description = "课程标签名称")
    private String courseTagName;

    @Schema(description = "讲义内容类型")
    private String lectureContentType;

    @Schema(description = "讲义附件文件URL（PDF格式）")
    private String attachmentFile;

    @Schema(description = "讲义附件原始文件名")
    private String attachmentName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
