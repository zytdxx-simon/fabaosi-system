package com.qinlan.module.fabaosi.controller.app.course.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "移动端 - 课程标签 Response VO")
@Data
public class AppCourseTagRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "标签名称")
    private String name;

    @Schema(description = "排序")
    private Integer sort;
}
