package com.qinlan.module.fabaosi.controller.app.formsubmission.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 移动端 - 我的助念申请详情 Response VO
 *
 * @author 法宝寺
 */
@Schema(description = "移动端 - 我的助念申请详情 Response VO")
@Data
public class AppMyZhunianDetailRespVO {

    @Schema(description = "提交ID")
    private Long id;

    @Schema(description = "活动ID（如果没有关联活动则为null）")
    private Long activityId;

    @Schema(description = "活动名称")
    private String activityName;

    @Schema(description = "申请人姓名")
    private String applicantName;

    @Schema(description = "性别")
    private String gender;

    @Schema(description = "申请日期")
    private LocalDateTime applyDate;

    @Schema(description = "状态: PENDING-待审核 APPROVED-已审核通过 REJECTED-已拒绝")
    private String status;

    @Schema(description = "状态文本")
    private String statusText;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "拒绝原因")
    private String rejectReason;

    @Schema(description = "提交时间")
    private LocalDateTime submitTime;

    @Schema(description = "表单字段值列表")
    private List<FieldValueVO> fieldValues;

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
