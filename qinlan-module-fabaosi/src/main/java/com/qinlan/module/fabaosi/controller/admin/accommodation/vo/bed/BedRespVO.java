package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.bed;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 床位 Response VO")
@Data
@ExcelIgnoreUnannotated
public class BedRespVO {

    @Schema(description = "编号")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "房间ID")
    @ExcelProperty("房间ID")
    private Long roomId;

    @Schema(description = "挂载层级：BUILDING-楼栋 UNIT-单元 ROOM-房间")
    @ExcelProperty("挂载层级")
    private String parentType;

    @Schema(description = "挂载层级对应的ID")
    private Long parentId;

    @Schema(description = "完整路径")
    @ExcelProperty("完整路径")
    private String fullPath;

    @Schema(description = "性别限制（来自房间/层级）")
    @ExcelProperty("性别限制")
    private String gender;

    @Schema(description = "房号")
    @ExcelProperty("房号")
    private String roomNo;

    @Schema(description = "床号")
    @ExcelProperty("床号")
    private String bedNo;

    @Schema(description = "位置")
    @ExcelProperty("位置")
    private String position;

    @Schema(description = "状态：VACANT-空闲 OCCUPIED-已入住 DISABLED-停用")
    @ExcelProperty("状态")
    private String status;

    @Schema(description = "当前住户ID")
    private Long currentResidentId;

    @Schema(description = "当前住户姓名")
    @ExcelProperty("当前住户")
    private String currentResidentName;

    @Schema(description = "当前入住时间")
    @ExcelProperty("入住时间")
    private LocalDateTime currentCheckInTime;

    @Schema(description = "预计离开时间")
    @ExcelProperty("预计离开时间")
    private LocalDateTime expectedCheckOutTime;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "备注")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}
