package com.qinlan.module.fabaosi.controller.admin.warehouseasset.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 库房资产变更 Request VO")
@Data
public class WarehouseAssetChangeReqVO {

    @Schema(description = "资产编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "资产编号不能为空")
    private Long id;

    @Schema(description = "变更类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "INBOUND")
    @NotNull(message = "变更类型不能为空")
    private String changeType;

    @Schema(description = "资产类别ID", example = "1")
    private Long categoryId;

    @Schema(description = "资产类别名称", example = "办公家具")
    private String categoryName;

    @Schema(description = "资产编号", example = "ZC001")
    private String materialCode;

    @Schema(description = "变更后库存", example = "10")
    private Integer quantity;

    @Schema(description = "资产名称", example = "办公桌")
    private String materialName;

    @Schema(description = "规格/型号", example = "1.4m*0.7m")
    private String specification;

    @Schema(description = "使用人", example = "李四")
    private String userName;

    @Schema(description = "备注", example = "变更原因说明")
    private String remark;

}
