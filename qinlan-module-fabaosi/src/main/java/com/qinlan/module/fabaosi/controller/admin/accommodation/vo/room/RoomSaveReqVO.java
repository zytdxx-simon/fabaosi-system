package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.room;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 房间新增/修改 Request VO")
@Data
public class RoomSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "单元ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "单元不能为空")
    private Long unitId;

    @Schema(description = "房号", requiredMode = Schema.RequiredMode.REQUIRED, example = "101")
    @NotEmpty(message = "房号不能为空")
    private String roomNo;

    @Schema(description = "性别限制：MAN-男 WOMEN-女 NOLIMIT-不限", requiredMode = Schema.RequiredMode.REQUIRED, example = "WOMEN")
    @NotEmpty(message = "性别限制不能为空")
    private String gender;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "备注")
    private String remark;

}
