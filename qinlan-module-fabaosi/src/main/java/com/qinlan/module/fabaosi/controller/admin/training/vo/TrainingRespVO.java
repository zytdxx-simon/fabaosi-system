package com.qinlan.module.fabaosi.controller.admin.training.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 培训课程 Response VO")
@Data
public class TrainingRespVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "副标题/介绍语")
    private String subtitle;

    @Schema(description = "详细介绍/内容")
    private String description;

    @Schema(description = "培训时长")
    private String duration;

    @Schema(description = "培训周期/时间")
    private String schedule;

    @Schema(description = "人数限制")
    private Integer maxParticipants;

    @Schema(description = "当前报名人数")
    private Integer currentParticipants;

    @Schema(description = "级别")
    private String level;

    @Schema(description = "主题色")
    private String theme;

    @Schema(description = "排序号")
    private Integer sort;

    @Schema(description = "关联报名表单编号")
    private Long formId;

    @Schema(description = "关联表单名称")
    private String formName;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
