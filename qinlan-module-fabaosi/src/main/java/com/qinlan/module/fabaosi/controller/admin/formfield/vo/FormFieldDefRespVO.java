package com.qinlan.module.fabaosi.controller.admin.formfield.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 基础字段定义 Response VO")
@Data
@ExcelIgnoreUnannotated
public class FormFieldDefRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "字段编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "name")
    @ExcelProperty("字段编码")
    private String fieldCode;

    @Schema(description = "显示名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "姓名")
    @ExcelProperty("显示名称")
    private String label;

    @Schema(description = "控件类型")
    @ExcelProperty("控件类型")
    private String widgetType;

    @Schema(description = "数据类型")
    @ExcelProperty("数据类型")
    private String dataType;

    @Schema(description = "选项来源")
    private String optionSource;

    @Schema(description = "字典 type")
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

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：0-启用 1-停用")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "备注")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}
