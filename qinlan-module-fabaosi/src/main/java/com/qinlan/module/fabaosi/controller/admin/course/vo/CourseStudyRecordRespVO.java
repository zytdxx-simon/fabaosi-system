package com.qinlan.module.fabaosi.controller.admin.course.vo;

import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程学习心得 响应 VO
 *
 * @author fabaosi
 */
@Schema(description = "管理后台 - 课程学习心得 Response VO")
@Data
public class CourseStudyRecordRespVO {

    @Schema(description = "记录编号", example = "1")
    private Long id;

    @Schema(description = "课程ID", example = "1")
    private Long courseId;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @ExcelProperty("姓名")
    @Schema(description = "姓名", example = "张三")
    private String userName;

    @ExcelProperty("手机号")
    @Schema(description = "手机号", example = "13800138000")
    private String userMobile;

    @ExcelProperty("学习时间")
    @Schema(description = "学习时间", example = "2026-06-04 10:00:00")
    private LocalDateTime studyTime;

    @ExcelProperty("心得内容")
    @Schema(description = "学习心得")
    private String studyNotes;

    @ExcelProperty("提交时间")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
