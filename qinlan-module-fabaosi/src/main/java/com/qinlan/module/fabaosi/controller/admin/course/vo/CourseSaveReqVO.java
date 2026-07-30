package com.qinlan.module.fabaosi.controller.admin.course.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 课程保存 Request VO")
@Data
public class CourseSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "净缘课程")
    @NotEmpty(message = "标题不能为空")
    private String title;

    @Schema(description = "作者", example = "张老师")
    private String author;

    @Schema(description = "所属学修班ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "所属学修班不能为空")
    private Long trainingId;

    @Schema(description = "课程类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "LECTURE")
    @NotEmpty(message = "课程类型不能为空")
    private String courseType;

    @Schema(description = "发布时间")
    private LocalDateTime publishTime;

    @Schema(description = "封面图片URL")
    private String coverImage;

    @Schema(description = "音频文件URL（仅音频类型课程使用）")
    private String audioFile;

    @Schema(description = "课程时长（秒）", example = "1800")
    private Integer courseDuration;

    @Schema(description = "图文内容（富文本）")
    private String content;

    @Schema(description = "排序（数字越大越靠后，默认0）", example = "0")
    private Integer sortOrder;

    @Schema(description = "课程标签ID", example = "1")
    private Long courseTagId;

    @Schema(description = "讲义内容类型（RICH_TEXT/图文内容, ATTACHMENT/附件）", example = "RICH_TEXT")
    private String lectureContentType;

    @Schema(description = "讲义附件文件URL（PDF格式存储）")
    private String attachmentFile;

    @Schema(description = "讲义附件原始文件名")
    private String attachmentName;

}
