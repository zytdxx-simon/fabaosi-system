package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.unit;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 单元新增/修改 Request VO")
@Data
public class UnitSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "楼栋ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "楼栋不能为空")
    private Long buildingId;

    @Schema(description = "单元名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "西二1")
    @NotEmpty(message = "单元名称不能为空")
    private String name;

    @Schema(description = "性别限制：MAN-男 WOMEN-女 NOLIMIT-不限", requiredMode = Schema.RequiredMode.REQUIRED, example = "WOMEN")
    @NotEmpty(message = "性别限制不能为空")
    private String gender;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "备注")
    private String remark;

}
