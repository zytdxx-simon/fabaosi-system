package com.qinlan.module.fabaosi.controller.admin.inventorycheck.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "管理后台 - 盘点单保存 Request VO")
@Data
public class InventoryCheckSaveReqVO {

    @Schema(description = "盘点单ID（更新时必填）", example = "1")
    private Long id;

    @Schema(description = "库房ID", example = "1")
    private Long warehouseId;

    @Schema(description = "库房名称", example = "一号库房")
    private String warehouseName;

    @Schema(description = "盘点类型：1全盘 2抽盘", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "盘点类型不能为空")
    private Integer checkType;

    @Schema(description = "盘点人", example = "张三")
    private String checkUser;

    @Schema(description = "备注", example = "月度盘点")
    private String remark;

    @Schema(description = "盘点明细列表")
    private List<InventoryCheckItemVO> items;

}
