package com.qinlan.module.fabaosi.controller.admin.buddhism.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 佛事 Response VO")
@Data
public class BuddhismRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "类型")
    private String type;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "佛事简介")
    private String summary;

    @Schema(description = "详情介绍")
    private String introduction;

    @Schema(description = "功德利益")
    private String benefits;

    @Schema(description = "参与流程")
    private String process;

    @Schema(description = "是否显示财务信息")
    private Boolean showFinance;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：0-启用 1-停用")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
