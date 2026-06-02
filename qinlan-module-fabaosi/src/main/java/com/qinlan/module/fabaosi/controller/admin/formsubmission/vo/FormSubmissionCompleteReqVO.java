package com.qinlan.module.fabaosi.controller.admin.formsubmission.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 处理完成表单提交 Request VO")
@Data
public class FormSubmissionCompleteReqVO {

    @Schema(description = "提交ID", required = true, example = "1024")
    @NotNull(message = "提交ID不能为空")
    private Long id;

    @Schema(description = "处理备注", example = "已联系维修人员处理")
    private String remark;

}
