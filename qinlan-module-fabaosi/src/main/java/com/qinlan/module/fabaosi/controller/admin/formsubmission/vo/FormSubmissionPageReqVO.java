package com.qinlan.module.fabaosi.controller.admin.formsubmission.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 表单提交分页 Request VO")
@Data
public class FormSubmissionPageReqVO extends PageParam {

    @Schema(description = "表单类型", example = "accommodation")
    private String formType;

    @Schema(description = "表单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long formId;

    @Schema(description = "业务类型", example = "activity")
    private String bizType;

    @Schema(description = "业务编号", example = "2048")
    private Long bizId;

    @Schema(description = "提交人编号")
    private Long submitterUserId;

    @Schema(description = "提交时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] submitTime;

    @Schema(description = "按字段值过滤")
    private List<FieldFilterVO> fieldFilters;

    @Data
    @Schema(description = "字段值过滤项")
    public static class FieldFilterVO {

        @Schema(description = "字段编码")
        private String fieldCode;

        /** 操作：EQ / LIKE / GE / LE / BETWEEN. */
        @Schema(description = "操作：EQ/LIKE/GE/LE/BETWEEN")
        private String op;

        /** EQ / LIKE / GE / LE 用 value；BETWEEN 用 value + value2. */
        @Schema(description = "值")
        private String value;

        @Schema(description = "区间右值（仅 BETWEEN）")
        private String value2;

    }

}
