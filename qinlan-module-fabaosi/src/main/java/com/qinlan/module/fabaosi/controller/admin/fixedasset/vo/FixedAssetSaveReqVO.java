package com.qinlan.module.fabaosi.controller.admin.fixedasset.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "管理后台 - 固定资产保存 Request VO")
@Data
public class FixedAssetSaveReqVO {

    @Schema(description = "资产编号（更新时必填）", example = "1")
    private Long id;

    @Schema(description = "所属部门ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long deptId;

    @Schema(description = "资产编号", example = "ZC001")
    private String assetCode;

    @Schema(description = "资产名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "办公桌")
    @NotBlank(message = "资产名称不能为空")
    private String assetName;

    @Schema(description = "规格/型号", example = "1.4m*0.7m")
    private String specification;

    @Schema(description = "单价（元）", example = "1500.00")
    private BigDecimal unitPrice;

    @Schema(description = "数量", example = "1")
    private Integer quantity;

    @Schema(description = "购入日期", example = "2024-01-01")
    private LocalDate purchaseDate;

    @Schema(description = "使用/保管地点", example = "一楼会议室")
    private String location;

    @Schema(description = "使用人/保管人", example = "张三")
    private String userName;

    @Schema(description = "交接日期", example = "2024-01-15")
    private LocalDate handoverDate;

    @Schema(description = "监管人", example = "李四")
    private String supervisor;

    @Schema(description = "备注", example = "备注说明")
    private String remark;

    @Schema(description = "使用/保管地点ID", example = "1")
    private Long locationId;

    @Schema(description = "资产分类ID", example = "1")
    private Long categoryId;

}
