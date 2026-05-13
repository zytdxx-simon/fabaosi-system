package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.resident;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 住宿人员 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ResidentRespVO {

    @Schema(description = "编号")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "姓名")
    @ExcelProperty("姓名")
    private String name;

    @Schema(description = "性别：0-男 1-女")
    @ExcelProperty("性别")
    private Integer gender;

    @Schema(description = "年龄")
    @ExcelProperty("年龄")
    private Integer age;

    @Schema(description = "身份证号")
    @ExcelProperty("身份证号")
    private String idCard;

    @Schema(description = "联系电话")
    @ExcelProperty("联系电话")
    private String phone;

    @Schema(description = "分类")
    @ExcelProperty("分类")
    private String category;

    @Schema(description = "来源：0-手动 1-报名")
    @ExcelProperty("来源")
    private Integer sourceType;

    @Schema(description = "来源报名ID")
    private Long sourceSubmissionId;

    @Schema(description = "备注")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "当前在住床位ID（无则为 null）")
    private Long currentBedId;

    @Schema(description = "当前在住床位描述")
    private String currentBedDesc;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}
