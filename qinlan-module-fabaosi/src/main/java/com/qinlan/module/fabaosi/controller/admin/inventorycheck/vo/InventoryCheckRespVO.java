package com.qinlan.module.fabaosi.controller.admin.inventorycheck.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 盘点单 Response VO")
@Data
public class InventoryCheckRespVO {

    @Schema(description = "盘点单ID", example = "1")
    private Long id;

    @Schema(description = "盘点单号", example = "CK20260619001")
    private String checkNo;

    @Schema(description = "库房ID", example = "1")
    private Long warehouseId;

    @Schema(description = "库房名称", example = "一号库房")
    private String warehouseName;

    @Schema(description = "盘点类型：1全盘 2抽盘", example = "1")
    private Integer checkType;

    @Schema(description = "单据状态：0草稿 1已盘点 2审核完成 3作废", example = "0")
    private Integer status;

    @Schema(description = "盘点人", example = "张三")
    private String checkUser;

    @Schema(description = "审核人", example = "李四")
    private String auditUser;

    @Schema(description = "审核时间")
    private LocalDateTime auditTime;

    @Schema(description = "备注", example = "月度盘点")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "盘点明细列表")
    private List<InventoryCheckItemVO> items;

}
