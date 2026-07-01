package com.qinlan.module.fabaosi.controller.admin.training.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 学修统计 Response VO")
@Data
public class TrainingStatisticsRespVO {

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long userId;

    @Schema(description = "姓名", example = "张三")
    private String name;

    @Schema(description = "性别", example = "male")
    private String gender;

    @Schema(description = "手机号", example = "13800138000")
    private String mobile;

    @Schema(description = "文化程度", example = "本科")
    private String education;

    @Schema(description = "地址", example = "北京市朝阳区")
    private String address;

    @Schema(description = "昵称/法名", example = "净心")
    private String nickname;

    @Schema(description = "学习心得提交数", example = "5")
    private Integer studyNotesCount;

    @Schema(description = "该学修班总课程数", example = "20")
    private Integer totalCourseCount;

    @Schema(description = "打卡完成数（浏览过课程）", example = "10")
    private Integer completedCourseCount;

}
