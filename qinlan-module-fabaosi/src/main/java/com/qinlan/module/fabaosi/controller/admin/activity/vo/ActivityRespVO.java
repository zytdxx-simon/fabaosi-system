package com.qinlan.module.fabaosi.controller.admin.activity.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 活动 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ActivityRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "禅修体验活动")
    @ExcelProperty("标题")
    private String title;

    @Schema(description = "描述", example = "面向初学者的禅修体验")
    @ExcelProperty("描述")
    private String description;

    @Schema(description = "图文内容")
    @ExcelProperty("图文内容")
    private String graphicContent;

    @Schema(description = "活动介绍", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("活动介绍")
    private String introduction;

    @Schema(description = "参与人数", requiredMode = Schema.RequiredMode.REQUIRED, example = "30")
    @ExcelProperty("参与人数")
    private Integer participantCount;

    @Schema(description = "要求", example = "身心健康，请着宽松衣物")
    @ExcelProperty("要求")
    private String requirements;

    @Schema(description = "是否住宿", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    @ExcelProperty("是否住宿")
    private Boolean needAccommodation;

    @Schema(description = "关联报名表单编号", example = "2048")
    @ExcelProperty("关联报名表单编号")
    private Long registrationFormId;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}
