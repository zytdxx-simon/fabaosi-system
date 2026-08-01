package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roomtype;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 住房类型新增/修改 Request VO")
@Data
public class RoomTypeSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "住房类型名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "女众居士寮房")
    @NotEmpty(message = "住房类型名称不能为空")
    private String name;

    @Schema(description = "性别限制：MAN-男 WOMAN-女 NOLIMIT-不限", requiredMode = Schema.RequiredMode.REQUIRED, example = "WOMAN")
    @NotEmpty(message = "性别限制不能为空")
    private String gender;

    @Schema(description = "排序", example = "1")
    private Integer sort;

    @Schema(description = "备注")
    private String remark;

}
