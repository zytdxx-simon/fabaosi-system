package com.qinlan.module.fabaosi.controller.admin.course.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 课程标签保存 Request VO")
@Data
public class CourseTagSaveReqVO {

    @Schema(description = "标签ID", example = "1")
    private Long id;

    @Schema(description = "所属学修班ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "所属学修班不能为空")
    private Long trainingId;

    @Schema(description = "标签名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "净土")
    @NotEmpty(message = "标签名称不能为空")
    private String name;

    @Schema(description = "排序", example = "0")
    private Integer sort;

}
