package com.qinlan.module.fabaosi.controller.admin.formfield.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 基础字段定义新增/修改 Request VO")
@Data
public class FormFieldDefSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "字段编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "name")
    @NotEmpty(message = "字段编码不能为空")
    @Pattern(regexp = "^[a-zA-Z][a-zA-Z0-9_]{0,63}$", message = "字段编码只能包含字母、数字、下划线，且必须以字母开头")
    private String fieldCode;

    @Schema(description = "显示名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "姓名")
    @NotEmpty(message = "显示名称不能为空")
    private String label;

    @Schema(description = "控件类型", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "INPUT")
    @NotEmpty(message = "控件类型不能为空")
    private String widgetType;

    @Schema(description = "数据类型", example = "STRING")
    private String dataType;

    @Schema(description = "选项来源：MANUAL/DICT", example = "DICT")
    private String optionSource;

    @Schema(description = "字典 type", example = "system_user_sex")
    private String optionDictType;

    @Schema(description = "手填选项 JSON")
    private String optionItems;

    @Schema(description = "占位提示")
    private String placeholder;

    @Schema(description = "默认值")
    private String defaultValue;

    @Schema(description = "最大长度")
    private Integer maxLength;

    @Schema(description = "最小值")
    private BigDecimal minValue;

    @Schema(description = "最大值")
    private BigDecimal maxValue;

    @Schema(description = "排序", example = "0")
    private Integer sort;

    @Schema(description = "状态：0-启用 1-停用", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

}
