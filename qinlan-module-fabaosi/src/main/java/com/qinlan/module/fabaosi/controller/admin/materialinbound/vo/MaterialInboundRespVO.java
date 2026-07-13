package com.qinlan.module.fabaosi.controller.admin.materialinbound.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 物资入库 Response VO")
@Data
public class MaterialInboundRespVO {

    @Schema(description = "入库编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "物资名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "大米")
    private String materialName;

    @Schema(description = "物资编码", example = "WL001")
    private String materialCode;

    @Schema(description = "规格型号", example = "5kg/袋")
    private String specification;

    @Schema(description = "单位（箱/桶/瓶/斤/件）", requiredMode = Schema.RequiredMode.REQUIRED, example = "箱")
    private String unit;

    @Schema(description = "采购单价（元）", example = "50.00")
    private BigDecimal purchasePrice;

    @Schema(description = "建议售价（元）", example = "60.00")
    private BigDecimal suggestedPrice;

    @Schema(description = "警戒库存", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    private Integer warningStock;

    @Schema(description = "所属分类ID", example = "1")
    private Long categoryId;

    @Schema(description = "分类名称", example = "粮油类")
    private String categoryName;

    @Schema(description = "是否售卖（0否 1是）", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Integer isForSale;

    @Schema(description = "存放库房", example = "一号库房")
    private String storageRoom;

    @Schema(description = "保质期（天）", example = "365")
    private Integer shelfLife;

    @Schema(description = "当前库存数量", example = "100")
    private Integer stockQuantity;

    @Schema(description = "备注", example = "注意防潮")
    private String remark;

    @Schema(description = "入库数量", example = "100")
    private Integer quantity;

    @Schema(description = "是否已红冲（0否 1是）", example = "0")
    private Integer reversed;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
