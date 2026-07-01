package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 占用记录 Response VO")
@Data
@ExcelIgnoreUnannotated
public class BedOccupancyRespVO {

    @Schema(description = "编号")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "床位ID")
    private Long bedId;

    @Schema(description = "床位描述（住房类型/楼栋/单元/房号/床号）")
    @ExcelProperty("床位")
    private String bedDesc;

    @Schema(description = "住宿人员ID")
    private Long residentId;

    @Schema(description = "住宿人员姓名")
    @ExcelProperty("住宿人员")
    private String residentName;

    @Schema(description = "来源类型：MANUAL-直接登记 ACTIVITY-活动报名 ACCOMMODATION-住宿申请")
    @ExcelProperty("来源")
    private String sourceType;

    @Schema(description = "入住时间")
    @ExcelProperty("入住时间")
    private LocalDateTime checkInTime;

    @Schema(description = "离开时间")
    @ExcelProperty("离开时间")
    private LocalDateTime checkOutTime;

    @Schema(description = "状态：0-在住 1-已退")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "备注")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}
