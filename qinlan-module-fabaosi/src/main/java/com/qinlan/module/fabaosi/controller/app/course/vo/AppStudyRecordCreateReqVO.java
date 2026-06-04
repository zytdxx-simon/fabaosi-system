package com.qinlan.module.fabaosi.controller.app.course.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Schema(description = "移动端 - 学习记录创建 Request VO")
@Data
public class AppStudyRecordCreateReqVO {

    @Schema(description = "课程ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "课程ID不能为空")
    private Long courseId;

    @Schema(description = "学习心得（非必填）", example = "收获很多")
    private String studyNotes;

}
