package com.qinlan.module.fabaosi.controller.admin.training.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 用户学习心得详情 Response VO")
@Data
public class UserStudyNotesRespVO {

    @Schema(description = "记录ID", example = "1")
    private Long id;

    @Schema(description = "课程ID", example = "1")
    private Long courseId;

    @Schema(description = "课程标题", example = "佛法基础")
    private String courseTitle;

    @Schema(description = "学习时间")
    private String studyTime;

    @Schema(description = "学习心得")
    private String studyNotes;

    @Schema(description = "提交时间")
    private String createTime;

}
