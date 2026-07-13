package com.qinlan.module.fabaosi.controller.admin.inventorycheck.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 盘点单分页查询 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class InventoryCheckPageReqVO extends PageParam {

    @Schema(description = "库房ID", example = "1")
    private Long warehouseId;

    @Schema(description = "盘点单号", example = "CK20260619001")
    private String checkNo;

    @Schema(description = "单据状态：0草稿 1已盘点 2审核完成 3作废")
    private Integer status;

    @Schema(description = "盘点类型：1全盘 2抽盘")
    private Integer checkType;

}
