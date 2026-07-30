package com.qinlan.module.fabaosi.controller.admin.course.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 课程合集分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CourseCollectionPageReqVO extends PageParam {

    @Schema(description = "合集名称", example = "净土")
    private String name;

    @Schema(description = "所属学修班ID", example = "1")
    private Long trainingId;

    @Schema(description = "课程标签ID", example = "1")
    private Long courseTagId;

}
