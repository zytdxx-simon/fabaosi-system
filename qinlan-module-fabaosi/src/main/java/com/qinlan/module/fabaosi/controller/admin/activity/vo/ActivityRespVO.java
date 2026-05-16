package com.qinlan.module.fabaosi.controller.admin.activity.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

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

    @Schema(description = "作者", example = "张三")
    @ExcelProperty("作者")
    private String author;

    @Schema(description = "封面图片URL")
    @ExcelProperty("封面图片")
    private String coverImage;

    @Schema(description = "描述", example = "面向初学者的禅修体验")
    @ExcelProperty("描述")
    private String description;

    @Schema(description = "图文内容")
    @ExcelProperty("图文内容")
    private String graphicContent;

    @Schema(description = "活动介绍")
    @ExcelProperty("活动介绍")
    private String introduction;

    @Schema(description = "参与人数", example = "30")
    @ExcelProperty("参与人数")
    private Integer participantCount;

    @Schema(description = "已报名人数", example = "15")
    private Integer registeredCount;

    @Schema(description = "要求", example = "身心健康，请着宽松衣物")
    @ExcelProperty("要求")
    private String requirements;

    @Schema(description = "允许住宿", example = "true")
    @ExcelProperty("允许住宿")
    private Boolean needAccommodation;

    @Schema(description = "关联住宿表单编号", example = "2049")
    @ExcelProperty("关联住宿表单编号")
    private Long accommodationFormId;

    @Schema(description = "是否有报名表单", example = "true")
    @ExcelProperty("是否有报名表单")
    private Boolean hasRegistrationForm;

    @Schema(description = "关联报名表单编号", example = "2048")
    @ExcelProperty("关联报名表单编号")
    private Long registrationFormId;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "活动类型", example = "法会")
    @ExcelProperty("活动类型")
    private String activityType;

    @Schema(description = "活动开始时间")
    @ExcelProperty("活动开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Schema(description = "活动结束时间")
    @ExcelProperty("活动结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @Schema(description = "活动地点", example = "清净禅寺禅堂")
    @ExcelProperty("活动地点")
    private String location;

    @Schema(description = "活动状态", example = "REGISTRATION_OPEN")
    @ExcelProperty("活动状态")
    private String status;

}
