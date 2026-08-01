package com.qinlan.module.fabaosi.controller.admin.course.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Schema(description = "管理后台 - 课程合集创建/修改 Request VO")
@Data
public class CourseCollectionSaveReqVO {

    @Schema(description = "合集ID", example = "1")
    private Long id;

    @Schema(description = "合集名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "净土经典系列")
    @NotBlank(message = "合集名称不能为空")
    private String name;

    @Schema(description = "封面图片URL", example = "https://example.com/cover.jpg")
    private String coverImage;

    @Schema(description = "介绍", example = "本合集包含净土经典系列课程")
    private String description;

    @Schema(description = "所属学修班ID", example = "1")
    private Long trainingId;

    @Schema(description = "课程标签ID", example = "1")
    private Long courseTagId;

    @Schema(description = "课程ID列表", example = "[1, 2, 3]")
    private List<Long> courseIds;

}
