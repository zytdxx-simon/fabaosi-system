package com.qinlan.module.fabaosi.controller.admin.course.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 课程合集 Response VO")
@Data
public class CourseCollectionRespVO {

    @Schema(description = "合集ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "合集名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "净土经典系列")
    private String name;

    @Schema(description = "封面图片URL", example = "https://example.com/cover.jpg")
    private String coverImage;

    @Schema(description = "介绍", example = "本合集包含净土经典系列课程")
    private String description;

    @Schema(description = "所属学修班ID", example = "1")
    private Long trainingId;

    @Schema(description = "所属学修班名称", example = "净缘班")
    private String trainingName;

    @Schema(description = "课程标签ID", example = "1")
    private Long courseTagId;

    @Schema(description = "课程标签名称", example = "基础课程")
    private String courseTagName;

    @Schema(description = "创建人", example = "admin")
    private String creator;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "课程数量", example = "5")
    private Integer courseCount;

    @Schema(description = "课程ID列表", example = "[1, 2, 3]")
    private List<Long> courseIds;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
