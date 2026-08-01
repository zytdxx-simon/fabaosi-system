package com.qinlan.module.fabaosi.controller.admin.warehouse.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 库房管理保存 Request VO")
@Data
public class WarehouseSaveReqVO {

    @Schema(description = "库房编号（更新时必填）", example = "1")
    private Long id;

    @Schema(description = "库房编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "WH001")
    @NotEmpty(message = "库房编码不能为空")
    private String warehouseCode;

    @Schema(description = "库房名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "原料库")
    @NotEmpty(message = "库房名称不能为空")
    private String warehouseName;

    @Schema(description = "库房类型（原料库/半成品库/成品库/备件库）", requiredMode = Schema.RequiredMode.REQUIRED, example = "原料库")
    @NotEmpty(message = "库房类型不能为空")
    private String warehouseType;

    @Schema(description = "位置", example = "A栋1楼")
    private String location;

    @Schema(description = "所属部门ID", example = "1")
    private Long deptId;

    @Schema(description = "负责人", example = "张三")
    private String manager;

    @Schema(description = "联系电话", example = "13800138000")
    private String contactPhone;

    @Schema(description = "库房状态（0启用 1停用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "库房状态不能为空")
    private Integer status;

    @Schema(description = "温湿度要求", example = "温度20-25℃，湿度40-60%")
    private String temperatureHumidity;

    @Schema(description = "盘点周期（天）", example = "30")
    private Integer checkCycle;

    @Schema(description = "最大容量", example = "1000.00")
    private BigDecimal maxCapacity;

    @Schema(description = "备注", example = "注意防潮")
    private String remark;

}
