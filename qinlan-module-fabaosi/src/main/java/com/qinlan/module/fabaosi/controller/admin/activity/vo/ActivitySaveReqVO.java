package com.qinlan.module.fabaosi.controller.admin.activity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import java.time.LocalDateTime;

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

    @Schema(description = "要求", example = "身心健康,请着宽松衣物")
    private String requirements;

    @Schema(description = "允许住宿", example = "true")
    private Boolean needAccommodation;

    @Schema(description = "关联住宿表单编号", example = "2049")
    private Long accommodationFormId;

    @Schema(description = "是否有报名表单", example = "true")
    private Boolean hasRegistrationForm;

    @Schema(description = "关联报名表单编号", example = "2048")
    private Long registrationFormId;

    @Schema(description = "活动类型", example = "法会")
    private String activityType;

    @Schema(description = "活动开始时间", example = "2026-05-12 00:00:00")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String startTime;

    @Schema(description = "活动结束时间", example = "2026-05-30 00:00:00")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String endTime;

    @Schema(description = "活动地点", example = "清净禅寺禅堂")
    private String location;

    @Schema(description = "活动状态", example = "REGISTRATION_OPEN")
    private String status;

}
