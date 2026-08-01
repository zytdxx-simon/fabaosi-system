package com.qinlan.module.fabaosi.controller.admin.course.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 课程分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CoursePageReqVO extends PageParam {

    @Schema(description = "标题", example = "净缘课程")
    private String title;

    @Schema(description = "所属学修班ID", example = "1")
    private Long trainingId;

    @Schema(description = "课程类型", example = "LECTURE")
    private String courseType;

    @Schema(description = "状态", example = "ENABLE")
    private String status;

    @Schema(description = "课程标签ID", example = "1")
    private Long courseTagId;

    @Schema(description = "是否按发布时间倒序（内部标记，非API参数）", hidden = true)
    private boolean orderByPublishTime;

}
