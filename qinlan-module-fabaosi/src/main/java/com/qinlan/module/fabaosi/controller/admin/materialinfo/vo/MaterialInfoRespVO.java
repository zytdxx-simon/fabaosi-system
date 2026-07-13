package com.qinlan.module.fabaosi.controller.admin.materialinfo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 物资信息 Response VO")
@Data
public class MaterialInfoRespVO {

    @Schema(description = "物资编号", example = "1")
    private Long id;

    @Schema(description = "物资编码", example = "WL001")
    private String materialCode;

    @Schema(description = "物资名称", example = "大米")
    private String materialName;

    @Schema(description = "所属分类ID", example = "1")
    private Long categoryId;

    @Schema(description = "分类名称", example = "粮食")
    private String categoryName;

    @Schema(description = "单位", example = "箱")
    private String unit;

    @Schema(description = "规格型号", example = "20件/箱")
    private String specification;

}
