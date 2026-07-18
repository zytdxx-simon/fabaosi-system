package com.qinlan.module.fabaosi.controller.admin.fixedasset.vo;

import cn.idev.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class FixedAssetImportVO {

    @ExcelProperty("资产编号")
    private String assetCode;

    @ExcelProperty("资产名称")
    private String assetName;

    @ExcelProperty("规格/型号")
    private String specification;

    @ExcelProperty("单价（元）")
    private BigDecimal unitPrice;

    @ExcelProperty("数量")
    private Integer quantity;

    @ExcelProperty("购入日期")
    private LocalDate purchaseDate;

    @ExcelProperty("使用/保管地点")
    private String location;

    @ExcelProperty("使用人/保管人")
    private String userName;

    @ExcelProperty("交接日期")
    private LocalDate handoverDate;

    @ExcelProperty("监管人")
    private String supervisor;

    @ExcelProperty("备注")
    private String remark;

}
