package com.qinlan.module.fabaosi.controller.admin.warehouseasset.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "管理后台 - 库房资产保存 Request VO")
@Data
public class WarehouseAssetSaveReqVO {

    @Schema(description = "资产编号（更新时必填）", example = "1")
    private Long id;

    @Schema(description = "所属库房ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "所属库房不能为空")
    private Long warehouseId;

    @Schema(description = "资产类别ID", example = "1")
    private Long categoryId;

    @Schema(description = "资产类别名称", example = "办公家具")
    private String categoryName;

    @Schema(description = "资产编号", example = "ZC001")
    private String materialCode;

    @Schema(description = "资产名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "办公桌")
    @NotEmpty(message = "资产名称不能为空")
    private String materialName;

    @Schema(description = "规格/型号", example = "1.4m*0.7m")
    private String specification;

    @Schema(description = "单价（元）", example = "1500.00")
    private BigDecimal unitPrice;

    @Schema(description = "数量", example = "10")
    private Integer quantity;

    @Schema(description = "购入日期", example = "2026-01-15")
    private LocalDate purchaseDate;

    @Schema(description = "使用人", example = "张三")
    private String userName;

    @Schema(description = "备注", example = "注意防潮")
    private String remark;

}
