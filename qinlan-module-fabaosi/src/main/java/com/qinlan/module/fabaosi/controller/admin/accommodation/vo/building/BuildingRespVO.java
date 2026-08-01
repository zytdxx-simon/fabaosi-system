package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.building;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 楼栋 Response VO")
@Data
@ExcelIgnoreUnannotated
public class BuildingRespVO {

    @Schema(description = "编号")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "住房类型ID")
    @ExcelProperty("住房类型ID")
    private Long roomTypeId;

    @Schema(description = "住房类型名称")
    @ExcelProperty("住房类型")
    private String roomTypeName;

    @Schema(description = "楼栋名称")
    @ExcelProperty("楼栋名称")
    private String name;

    @Schema(description = "性别限制：MAN-男 WOMAN-女 NOLIMIT-不限")
    @ExcelProperty("性别限制")
    private String gender;

    @Schema(description = "排序")
    @ExcelProperty("排序")
    private Integer sort;

    @Schema(description = "备注")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}
