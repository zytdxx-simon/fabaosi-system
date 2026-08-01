package com.qinlan.module.fabaosi.controller.app.formsubmission.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 移动端 - 我的住宿申请详情 Response VO
 *
 * @author 法宝寺
 */
@Schema(description = "移动端 - 我的住宿申请详情 Response VO")
@Data
public class AppMyAccommodationDetailRespVO {

    @Schema(description = "提交ID")
    private Long id;

    @Schema(description = "活动ID（如果没有关联活动则为null）")
    private Long activityId;

    @Schema(description = "活动名称（如果没有关联活动则为'自主申请'）")
    private String activityName;

    @Schema(description = "住宿人姓名")
    private String guestName;

    @Schema(description = "性别")
    private String gender;

    @Schema(description = "入住开始时间")
    private LocalDateTime checkInDate;

    @Schema(description = "预计离开时间")
    private LocalDateTime checkOutDate;

    @Schema(description = "状态: PENDING-待审核 APPROVED-已审核通过 REJECTED-已拒绝 ARRANGED-已安排")
    private String status;

    @Schema(description = "状态文本")
    private String statusText;

    @Schema(description = "床位完整路径")
    private String bedPath;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "拒绝原因")
    private String rejectReason;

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
