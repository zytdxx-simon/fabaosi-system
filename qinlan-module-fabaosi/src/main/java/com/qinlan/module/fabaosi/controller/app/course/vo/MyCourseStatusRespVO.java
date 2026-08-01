package com.qinlan.module.fabaosi.controller.app.course.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 移动端 - 我的课程状态 Response VO
 *
 * @author fabaosi
 */
@Schema(description = "移动端 - 我的课程状态 Response VO")
@Data
public class MyCourseStatusRespVO {

    @Schema(description = "课程ID", example = "1")
    private Long courseId;

    @Schema(description = "学习状态: NOT_STUDIED-未学习, IN_PROGRESS-学习中, COMPLETED-打卡完成")
    private String status;

    @Schema(description = "最近浏览时间")
    private LocalDateTime lastViewTime;

}
