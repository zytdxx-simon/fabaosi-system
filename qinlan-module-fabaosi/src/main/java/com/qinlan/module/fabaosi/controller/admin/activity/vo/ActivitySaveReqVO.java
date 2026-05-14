package com.qinlan.module.fabaosi.controller.admin.activity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 活动新增/修改 Request VO")
@Data
public class ActivitySaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "禅修体验活动")
    @NotEmpty(message = "标题不能为空")
    private String title;

    @Schema(description = "作者", example = "张三")
    private String author;

    @Schema(description = "封面图片URL", example = "https://example.com/cover.jpg")
    private String coverImage;

    @Schema(description = "描述", example = "面向初学者的禅修体验")
    private String description;

    @Schema(description = "图文内容")
    private String graphicContent;

    @Schema(description = "活动介绍")
    private String introduction;

    @Schema(description = "参与人数", example = "30")
    private Integer participantCount;

    @Schema(description = "要求", example = "身心健康，请着宽松衣物")
    private String requirements;

    @Schema(description = "允许住宿", example = "true")
    private Boolean needAccommodation;

    @Schema(description = "关联住宿表单编号", example = "2049")
    private Long accommodationFormId;

    @Schema(description = "是否有报名表单", example = "true")
    private Boolean hasRegistrationForm;

    @Schema(description = "关联报名表单编号", example = "2048")
    private Long registrationFormId;

}
