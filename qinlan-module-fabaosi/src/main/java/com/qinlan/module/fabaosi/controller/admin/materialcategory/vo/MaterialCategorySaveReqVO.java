package com.qinlan.module.fabaosi.controller.admin.materialcategory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 物资分类保存 Request VO")
@Data
public class MaterialCategorySaveReqVO {

    @Schema(description = "分类编号（更新时必填）", example = "1")
    private Long id;

    @Schema(description = "父分类编号（0或null=根节点）", example = "0")
    private Long parentId;

    @Schema(description = "分类名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "办公用品")
    @NotEmpty(message = "分类名称不能为空")
    private String name;

    @Schema(description = "分类描述", example = "办公用品类物资")
    private String description;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "排序不能为空")
    private Integer sort;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "所属库房ID（不传或null=全局分类）", example = "1")
    private Long warehouseId;

}
