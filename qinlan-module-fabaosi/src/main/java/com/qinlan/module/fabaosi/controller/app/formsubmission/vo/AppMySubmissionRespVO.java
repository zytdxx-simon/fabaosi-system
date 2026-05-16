package com.qinlan.module.fabaosi.controller.app.formsubmission.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 移动端 - 我的报名列表项 Response VO
 *
 * @author 法宝寺
 */
@Schema(description = "移动端 - 我的报名列表项 Response VO")
@Data
public class AppMySubmissionRespVO {

    @Schema(description = "提交ID")
    private Long id;

    @Schema(description = "活动ID")
    private Long activityId;

    @Schema(description = "活动标题")
    private String activityTitle;

    @Schema(description = "活动开始时间")
    private LocalDateTime startTime;

    @Schema(description = "活动结束时间")
    private LocalDateTime endTime;

    @Schema(description = "报名状态: PENDING-待确认 APPROVED-已确认 REJECTED-已拒绝")
    private String status;

    @Schema(description = "提交时间")
    private LocalDateTime submitTime;
}
