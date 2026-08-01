package com.qinlan.module.fabaosi.controller.admin.materialoutbound.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 物资出库 Response VO")
@Data
public class MaterialOutboundRespVO {

    @Schema(description = "出库编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "出库类型（1内部领用 2对外销售）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer outboundType;

    @Schema(description = "物资ID", example = "1")
    private Long materialId;

    @Schema(description = "物资名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "香烛")
    private String materialName;

    @Schema(description = "规格型号", example = "20cm")
    private String specification;

    @Schema(description = "单位（箱/桶/瓶/斤/件）", requiredMode = Schema.RequiredMode.REQUIRED, example = "箱")
    private String unit;

    @Schema(description = "出库数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "10.00")
    private BigDecimal quantity;

    @Schema(description = "领用人/购买人", example = "张三")
    private String receiverName;

    @Schema(description = "领用部门ID", example = "1")
    private Long deptId;

    @Schema(description = "用途", example = "大雄宝殿日常使用")
    private String purpose;

    @Schema(description = "销售单价", example = "15.00")
    private BigDecimal salePrice;

    @Schema(description = "采购单价", example = "10.00")
    private BigDecimal purchasePrice;

    @Schema(description = "销售金额", example = "150.00")
    private BigDecimal saleAmount;

    @Schema(description = "存放库房ID", example = "1")
    private Long warehouseId;

    @Schema(description = "存放库房名称", example = "一号库房")
    private String warehouseName;

    @Schema(description = "备注", example = "定期出库")
    private String remark;

    @Schema(description = "出库时间", example = "2025-06-19 10:00:00")
    private LocalDateTime outboundTime;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
