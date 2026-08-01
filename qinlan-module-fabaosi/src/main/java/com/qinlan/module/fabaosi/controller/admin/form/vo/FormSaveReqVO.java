package com.qinlan.module.fabaosi.controller.admin.form.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "管理后台 - 表单新增/修改 Request VO")
@Data
public class FormSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "表单名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "亲子活动报名")
    @NotEmpty(message = "表单名称不能为空")
    private String name;

    @Schema(description = "表单类型(数据字典 fabaosi_form_type)", example = "REGISTRATION")
    private String formType;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态：0-启用 1-停用", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "字段列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @Valid
    private List<FieldItemVO> fields;

    @Schema(description = "表单字段配置项")
    @Data
    public static class FieldItemVO {

        @Schema(description = "字段定义编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        @NotNull(message = "字段定义编号不能为空")
        private Long fieldDefId;

        @Schema(description = "重写显示名称", example = "姓名")
        private String labelOverride;

        @Schema(description = "是否必填", example = "true")
        private Boolean required;

        @Schema(description = "栅格列宽（12 半行 / 24 整行）", example = "24")
        private Integer colSpan;

        @Schema(description = "排序", example = "1")
        private Integer sort;

        @Schema(description = "重写默认值")
        private String defaultValueOverride;

        @Schema(description = "占位提示（直接更新字段定义）")
        private String placeholder;
    }

}
