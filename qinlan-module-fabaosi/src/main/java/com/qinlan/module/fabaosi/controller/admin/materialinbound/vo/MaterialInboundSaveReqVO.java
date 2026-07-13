package com.qinlan.module.fabaosi.controller.admin.materialinbound.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 物资入库保存 Request VO")
@Data
public class MaterialInboundSaveReqVO {

    @Schema(description = "入库编号（更新时必填）", example = "1")
    private Long id;

    @Schema(description = "物资名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "大米")
    @NotEmpty(message = "物资名称不能为空")
    private String materialName;

    @Schema(description = "物资编码", example = "WL001")
    private String materialCode;

    @Schema(description = "规格型号", example = "5kg/袋")
    private String specification;

    @Schema(description = "单位（箱/桶/瓶/斤/件）", requiredMode = Schema.RequiredMode.REQUIRED, example = "箱")
    @NotEmpty(message = "单位不能为空")
    private String unit;

    @Schema(description = "采购单价（元）", example = "50.00")
    private BigDecimal purchasePrice;

    @Schema(description = "建议售价（元）", example = "60.00")
    private BigDecimal suggestedPrice;

    @Schema(description = "警戒库存", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    @NotNull(message = "警戒库存不能为空")
    private Integer warningStock;

    @Schema(description = "所属分类ID", example = "1")
    private Long categoryId;

    @Schema(description = "是否售卖（0否 1是）", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "是否售卖不能为空")
    private Integer isForSale;

    @Schema(description = "存放库房", example = "一号库房")
    private String storageRoom;

    @Schema(description = "保质期（天）", example = "365")
    private Integer shelfLife;

    @Schema(description = "入库数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "入库数量不能为空")
    private Integer quantity;

    @Schema(description = "备注", example = "注意防潮")
    private String remark;

}
