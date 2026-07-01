package com.qinlan.module.fabaosi.controller.admin.training.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 用户课程完成情况 Response VO")
@Data
public class UserCourseCompletionRespVO {

    @Schema(description = "课程ID", example = "1")
    private Long courseId;

    @Schema(description = "课程标题", example = "佛法基础")
    private String courseTitle;

    @Schema(description = "课程时长（秒）", example = "3600")
    private Integer courseDuration;

    @Schema(description = "累计学习时长（秒）", example = "1800")
    private Integer totalStudySeconds;

    @Schema(description = "是否完成")
    private Boolean completed;

    @Schema(description = "完成百分比")
    private Integer completionPercent;

}
