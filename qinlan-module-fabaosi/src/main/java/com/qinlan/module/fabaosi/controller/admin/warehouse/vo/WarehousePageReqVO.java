package com.qinlan.module.fabaosi.controller.admin.warehouse.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 库房管理分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WarehousePageReqVO extends PageParam {

    @Schema(description = "库房编码", example = "WH001")
    private String warehouseCode;

    @Schema(description = "库房名称", example = "原料库")
    private String warehouseName;

    @Schema(description = "库房类型", example = "原料库")
    private String warehouseType;

    @Schema(description = "库房状态（0启用 1停用）", example = "0")
    private Integer status;

}
