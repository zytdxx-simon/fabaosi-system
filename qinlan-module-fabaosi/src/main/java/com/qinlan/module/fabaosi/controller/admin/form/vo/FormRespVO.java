package com.qinlan.module.fabaosi.controller.admin.form.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 表单 Response VO")
@Data
@ExcelIgnoreUnannotated
public class FormRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "表单名称")
    @ExcelProperty("表单名称")
    private String name;

    @Schema(description = "表单类型")
    @ExcelProperty("表单类型")
    private String formType;

    @Schema(description = "备注")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "状态：0-启用 1-停用")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "创建人")
    @ExcelProperty("创建人")
    private String creator;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}
