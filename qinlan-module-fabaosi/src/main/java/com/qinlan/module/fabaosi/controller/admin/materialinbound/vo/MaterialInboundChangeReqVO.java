package com.qinlan.module.fabaosi.controller.admin.materialinbound.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 物资入库变更 Request VO")
@Data
public class MaterialInboundChangeReqVO {

    @Schema(description = "入库编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "入库编号不能为空")
    private Long id;

    @Schema(description = "修改后库存", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "修改后库存不能为空")
    private Integer afterStock;

    @Schema(description = "规格型号", example = "500ml")
    private String specification;

    @Schema(description = "变更原因", requiredMode = Schema.RequiredMode.REQUIRED, example = "盘点调整")
    @NotEmpty(message = "变更原因不能为空")
    private String remark;

}
