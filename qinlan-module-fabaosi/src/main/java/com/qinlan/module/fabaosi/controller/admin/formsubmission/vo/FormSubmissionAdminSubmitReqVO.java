package com.qinlan.module.fabaosi.controller.admin.formsubmission.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 管理后台 - 手动添加报名 Request VO
 * 跳过登录校验、去重校验、黑名单校验、人数限制校验
 *
 * @author 法宝寺
 */
@Schema(description = "管理后台 - 手动添加报名 Request VO")
@Data
public class FormSubmissionAdminSubmitReqVO {

    @Schema(description = "表单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "表单编号不能为空")
    private Long formId;

    @Schema(description = "业务类型", example = "training")
    private String bizType;

    @Schema(description = "业务编号", example = "2048")
    private Long bizId;

    @Schema(description = "字段值列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "提交字段值不能为空")
    @Valid
    private List<FieldValueVO> values;

    @Schema(description = "报名状态（默认审核通过=1）", example = "1")
    private Integer status;

    @Schema(description = "字段值")
    @Data
    public static class FieldValueVO {

        @Schema(description = "字段编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "name")
        @NotEmpty(message = "字段编码不能为空")
        private String fieldCode;

        /** 单值字段：字符串/数字/日期字符串 yyyy-MM-dd HH:mm:ss；多选字段：JSON 数组字符串. */
        @Schema(description = "字段值", example = "张三")
        private String value;

    }

}
