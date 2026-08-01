package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 占用记录新增/修改 Request VO")
@Data
public class BedOccupancySaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "床位ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "床位不能为空")
    private Long bedId;

    @Schema(description = "住宿人员ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "住宿人员不能为空")
    private Long residentId;

    @Schema(description = "入住时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "入住时间不能为空")
    private LocalDateTime checkInTime;

    @Schema(description = "离开时间")
    private LocalDateTime checkOutTime;

    @Schema(description = "状态：0-在住 1-已退")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

}
