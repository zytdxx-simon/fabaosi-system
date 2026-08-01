package com.qinlan.module.fabaosi.controller.admin.buddhism.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 佛事新增/修改 Request VO")
@Data
public class BuddhismSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "祈福")
    @NotEmpty(message = "标题不能为空")
    private String title;

    @Schema(description = "类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "pray")
    @NotEmpty(message = "类型不能为空")
    private String type;

    @Schema(description = "图标", example = "pray")
    private String icon;

    @Schema(description = "佛事简介", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "佛事简介不能为空")
    private String summary;

    @Schema(description = "详情介绍")
    private String introduction;

    @Schema(description = "功德利益，按换行分隔")
    private String benefits;

    @Schema(description = "参与流程，按换行分隔")
    private String process;

    @Schema(description = "是否显示财务信息", example = "true")
    @NotNull(message = "是否显示财务信息不能为空")
    private Boolean showFinance;

    @Schema(description = "排序", example = "1")
    private Integer sort;

    @Schema(description = "状态：0-启用 1-停用", example = "0")
    @NotNull(message = "状态不能为空")
    private Integer status;

}
