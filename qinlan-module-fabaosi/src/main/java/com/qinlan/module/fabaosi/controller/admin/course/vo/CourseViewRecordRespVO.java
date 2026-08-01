package com.qinlan.module.fabaosi.controller.admin.course.vo;

import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程浏览记录 响应 VO
 *
 * @author fabaosi
 */
@Schema(description = "管理后台 - 课程浏览记录 Response VO")
@Data
public class CourseViewRecordRespVO {

    @Schema(description = "记录编号", example = "1")
    @ExcelProperty("记录编号")
    private Long id;

    @Schema(description = "课程 ID", example = "1")
    @ExcelProperty("课程 ID")
    private Long courseId;

    @Schema(description = "用户 ID", example = "1")
    @ExcelProperty("用户 ID")
    private Long userId;

    @Schema(description = "用户姓名", example = "张三")
    @ExcelProperty("用户姓名")
    private String userName;

    @Schema(description = "用户手机号", example = "13800138000")
    @ExcelProperty("用户手机号")
    private String userMobile;

    @Schema(description = "IP 地址", example = "192.168.1.1")
    @ExcelProperty("IP 地址")
    private String ipAddress;

    @Schema(description = "进入时间", example = "2026-06-23 10:00:00")
    @ExcelProperty("进入时间")
    private LocalDateTime enterTime;

    @Schema(description = "离开时间", example = "2026-06-23 10:05:00")
    @ExcelProperty("离开时间")
    private LocalDateTime leaveTime;

    @Schema(description = "停留时长（秒）", example = "300")
    @ExcelProperty("停留时长（秒）")
    private Integer viewSeconds;

}
