package com.qinlan.module.fabaosi.controller.admin.inventorycheck.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 盘点明细项 VO")
@Data
@ExcelIgnoreUnannotated
public class InventoryCheckItemVO {

    @Schema(description = "明细ID", example = "1")
    private Long id;

    @Schema(description = "盘点单ID", example = "1")
    private Long checkId;

    @Schema(description = "物资ID", example = "1")
    private Long materialId;

    @Schema(description = "物资编码", example = "WL001")
    @ExcelProperty("物资编码")
    private String materialCode;

    @Schema(description = "物资名称", example = "大米")
    @ExcelProperty("物资名称")
    private String materialName;

    @Schema(description = "规格型号", example = "20件/箱")
    @ExcelProperty("规格型号")
    private String specification;

    @Schema(description = "单位", example = "箱")
    @ExcelProperty("单位")
    private String unit;

    @Schema(description = "所属分类ID", example = "1")
    private Long categoryId;

    @Schema(description = "分类名称", example = "粮油类")
    @ExcelProperty("分类名称")
    private String categoryName;

    @Schema(description = "系统账面库存", example = "100")
    @ExcelProperty("账面库存")
    private Integer sysQty;

    @Schema(description = "实际盘点数量", example = "98")
    @ExcelProperty("实盘数量")
    private Integer realQty;

    @Schema(description = "差异数量", example = "-2")
    @ExcelProperty("差异")
    private Integer diffQty;

    @Schema(description = "差异原因", example = "损耗")
    @ExcelProperty("差异原因")
    private String diffReason;

    @Schema(description = "行备注", example = "")
    @ExcelProperty("备注")
    private String remark;

}
