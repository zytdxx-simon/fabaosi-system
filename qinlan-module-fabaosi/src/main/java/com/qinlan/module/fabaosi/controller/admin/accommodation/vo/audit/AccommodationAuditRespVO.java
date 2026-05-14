package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.audit;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 住宿审核 Response VO")
@Data
public class AccommodationAuditRespVO {

    @Schema(description = "编号（表单提交ID）")
    private Long id;

    @Schema(description = "表单编号")
    private Long formId;

    @Schema(description = "表单名称")
    private String formName;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "业务编号（活动ID）")
    private Long bizId;

    @Schema(description = "活动名称")
    private String activityName;

    @Schema(description = "来源类型：activity_registration-活动报名，manual-手动申请")
    private String sourceType;

    @Schema(description = "来源类型文本")
    private String sourceTypeText;

    @Schema(description = "提交人编号")
    private Long submitterUserId;

    @Schema(description = "提交时间")
    private LocalDateTime submitTime;

    @Schema(description = "状态：0-待审核，1-已通过，2-已拒绝")
    private Integer status;

    @Schema(description = "状态文本")
    private String statusText;

    @Schema(description = "拒绝原因")
    private String rejectReason;

    @Schema(description = "字段值列表")
    private List<ValueVO> values;

    @Schema(description = "字段编码 -> 字段值（前端表格便于直接读取）")
    private Map<String, Object> valueMap;

    @Schema(description = "姓名（从字段值中提取）")
    private String name;

    @Schema(description = "手机号（从字段值中提取）")
    private String phone;

    @Schema(description = "操作人")
    private String creator;

    @Schema(description = "操作人姓名")
    private String creatorName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Data
    public static class ValueVO {
        private Long fieldDefId;
        private String fieldCode;
        private String dataType;
        private String valueString;
        private java.math.BigDecimal valueNumber;
        private LocalDateTime valueDate;
        private String valueText;
    }

}
