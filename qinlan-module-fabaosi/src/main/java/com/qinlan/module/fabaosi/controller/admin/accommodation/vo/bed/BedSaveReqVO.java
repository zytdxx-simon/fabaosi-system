package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.bed;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 床位新增/修改 Request VO")
@Data
public class BedSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "房间ID（仅当parentType=ROOM时使用）", example = "1")
    private Long roomId;

    @Schema(description = "挂载层级：BUILDING-楼栋 UNIT-单元 ROOM-房间", requiredMode = Schema.RequiredMode.REQUIRED, example = "ROOM")
    @NotNull(message = "挂载层级不能为空")
    private String parentType;

    @Schema(description = "挂载层级对应的ID，根据parentType关联不同表", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "挂载节点ID不能为空")
    private Long parentId;

    @Schema(description = "床号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1号床")
    @NotEmpty(message = "床号不能为空")
    private String bedNo;

    @Schema(description = "位置：default/upper/lower/middle", example = "default")
    private String position;

    @Schema(description = "状态：VACANT-空闲 OCCUPIED-已入住 DISABLED-停用", example = "VACANT")
    private String status;

    @Schema(description = "性别限制：MAN-男 WOMAN-女 NOLIMIT-不限（冗余字段，系统自动从挂载节点继承）", example = "NOLIMIT")
    private String gender;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "备注")
    private String remark;

}
