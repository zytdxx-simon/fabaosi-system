package com.qinlan.module.fabaosi.controller.app.formsubmission.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 移动端 - 我的报名详情 Response VO
 *
 * @author 法宝寺
 */
@Schema(description = "移动端 - 我的报名详情 Response VO")
@Data
public class AppMySubmissionDetailRespVO {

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

    @Schema(description = "拒绝原因")
    private String rejectReason;

    @Schema(description = "表单字段值列表")
    private List<FieldValueVO> fieldValues;

    /**
     * 表单字段值
     */
    @Data
    public static class FieldValueVO {
        @Schema(description = "字段编码")
        private String fieldCode;

        @Schema(description = "字段名称")
        private String fieldName;

        @Schema(description = "字段值")
        private String fieldValue;
    }
}
