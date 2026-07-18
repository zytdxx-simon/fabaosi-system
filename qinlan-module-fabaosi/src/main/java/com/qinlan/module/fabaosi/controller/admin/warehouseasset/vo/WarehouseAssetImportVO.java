package com.qinlan.module.fabaosi.controller.admin.warehouseasset.vo;

import cn.idev.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 库房资产导入 VO
 */
@Data
public class WarehouseAssetImportVO {

    @ExcelProperty("资产类别")
    private String categoryName;

    @ExcelProperty("资产编号")
    private String materialCode;

    @ExcelProperty("资产名称")
    private String materialName;

    @ExcelProperty("规格/型号")
    private String specification;

    @ExcelProperty("单价")
    private BigDecimal unitPrice;

    @ExcelProperty("数量")
    private String quantity;

    @ExcelProperty("购入日期")
    private LocalDate purchaseDate;

    @ExcelProperty("使用人")
    private String userName;

    @ExcelProperty("备注")
    private String remark;

}
