package com.qinlan.module.fabaosi.controller.admin.course.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 课程标签 Response VO")
@Data
public class CourseTagRespVO {

    @Schema(description = "标签ID", example = "1")
    private Long id;

    @Schema(description = "所属学修班ID", example = "1")
    private Long trainingId;

    @Schema(description = "标签名称", example = "净土")
    private String name;

    @Schema(description = "排序", example = "0")
    private Integer sort;

    @Schema(description = "学修班名称", example = "净缘班")
    private String trainingName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
