package com.qinlan.module.fabaosi.controller.admin.formsubmission.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 表单提交 Response VO")
@Data
public class FormSubmissionRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "表单编号")
    private Long formId;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "业务编号")
    private Long bizId;

    @Schema(description = "提交人编号")
    private Long submitterUserId;

    @Schema(description = "提交人姓名")
    private String submitterName;

    @Schema(description = "提交人手机号")
    private String submitterMobile;

    @Schema(description = "提交时间")
    private LocalDateTime submitTime;

    @Schema(description = "状态：0-待审核，1-已通过，2-已拒绝，3-已完成")
    private Integer status;

    @Schema(description = "状态文本")
    private String statusText;

    @Schema(description = "处理备注")
    private String remark;

    @Schema(description = "是否在黑名单中")
    private Boolean isBlacklisted;

    @Schema(description = "拒绝原因")
    private String rejectReason;

    @Schema(description = "字段值列表")
    private List<ValueVO> values;

    /** 字段编码 -> 显示用值（已经按 dataType 转换）. */
    @Schema(description = "字段编码 -> 字段值（前端表格便于直接读取）")
    private Map<String, Object> valueMap;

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
