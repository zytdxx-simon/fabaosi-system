package com.qinlan.module.fabaosi.controller.admin.warehouse.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 库房管理 Response VO")
@Data
public class WarehouseRespVO {

    @Schema(description = "库房编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "库房编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "WH001")
    private String warehouseCode;

    @Schema(description = "库房名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "原料库")
    private String warehouseName;

    @Schema(description = "库房类型（原料库/半成品库/成品库/备件库）", requiredMode = Schema.RequiredMode.REQUIRED, example = "原料库")
    private String warehouseType;

    @Schema(description = "位置", example = "A栋1楼")
    private String location;

    @Schema(description = "所属部门ID", example = "1")
    private Long deptId;

    @Schema(description = "所属部门名称", example = "仓储部")
    private String deptName;

    @Schema(description = "负责人", example = "张三")
    private String manager;

    @Schema(description = "联系电话", example = "13800138000")
    private String contactPhone;

    @Schema(description = "库房状态（0启用 1停用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Integer status;

    @Schema(description = "温湿度要求", example = "温度20-25℃，湿度40-60%")
    private String temperatureHumidity;

    @Schema(description = "盘点周期（天）", example = "30")
    private Integer checkCycle;

    @Schema(description = "最大容量", example = "1000.00")
    private BigDecimal maxCapacity;

    @Schema(description = "备注", example = "注意防潮")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
