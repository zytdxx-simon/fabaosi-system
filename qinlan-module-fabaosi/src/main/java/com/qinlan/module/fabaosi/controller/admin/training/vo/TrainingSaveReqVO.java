package com.qinlan.module.fabaosi.controller.admin.training.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

@Schema(description = "管理后台 - 培训课程保存 Request VO")
@Data
public class TrainingSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "净缘培训班")
    @NotEmpty(message = "标题不能为空")
    private String title;

    @Schema(description = "副标题/介绍语", example = "结缘佛法 种下善根")
    private String subtitle;

    @Schema(description = "详细介绍/内容")
    private String description;

    @Schema(description = "培训时长", example = "3个月")
    private String duration;

    @Schema(description = "培训周期/时间", example = "每周日 9:00-11:30")
    private String schedule;

    @Schema(description = "人数限制", example = "50")
    private Integer maxParticipants;

    @Schema(description = "级别", example = "入门级")
    private String level;

    @Schema(description = "主题色", example = "green")
    private String theme;

    @Schema(description = "排序号", example = "1")
    private Integer sort;

    @Schema(description = "关联报名表单编号", example = "1")
    private Long formId;

}
