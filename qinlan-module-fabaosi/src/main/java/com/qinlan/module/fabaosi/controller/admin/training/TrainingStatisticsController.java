package com.qinlan.module.fabaosi.controller.admin.training;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.training.vo.TrainingStatisticsPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.training.vo.TrainingStatisticsRespVO;
import com.qinlan.module.fabaosi.controller.admin.training.vo.TrainingStatisticsSummaryRespVO;
import com.qinlan.module.fabaosi.controller.admin.training.vo.UserCourseCompletionRespVO;
import com.qinlan.module.fabaosi.controller.admin.training.vo.UserStudyNotesRespVO;
import com.qinlan.module.fabaosi.service.training.TrainingStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 学修统计")
@RestController
@RequestMapping("/fabaosi/training-statistics")
@Validated
@RequiredArgsConstructor
public class TrainingStatisticsController {

    private final TrainingStatisticsService trainingStatisticsService;

    @GetMapping("/page")
    @Operation(summary = "获取学修统计分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:training-statistics:query')")
    public CommonResult<PageResult<TrainingStatisticsRespVO>> getTrainingStatisticsPage(
            @Validated TrainingStatisticsPageReqVO pageReqVO) {
        return success(trainingStatisticsService.getTrainingStatisticsPage(pageReqVO));
    }

    @GetMapping("/summary")
    @Operation(summary = "获取学修统计汇总")
    @Parameter(name = "trainingId", description = "学修班ID", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:training-statistics:query')")
    public CommonResult<TrainingStatisticsSummaryRespVO> getTrainingStatisticsSummary(
            @RequestParam("trainingId") Long trainingId) {
        return success(trainingStatisticsService.getTrainingStatisticsSummary(trainingId));
    }

    @GetMapping("/user-study-notes")
    @Operation(summary = "获取用户学习心得列表")
    @Parameters({
            @Parameter(name = "userId", description = "用户ID", required = true),
            @Parameter(name = "trainingId", description = "学修班ID", required = true)
    })
    @PreAuthorize("@ss.hasPermission('fabaosi:training-statistics:query')")
    public CommonResult<List<UserStudyNotesRespVO>> getUserStudyNotes(
            @RequestParam("userId") Long userId,
            @RequestParam("trainingId") Long trainingId) {
        return success(trainingStatisticsService.getUserStudyNotes(userId, trainingId));
    }

    @GetMapping("/user-course-completion")
    @Operation(summary = "获取用户课程完成情况")
    @Parameters({
            @Parameter(name = "userId", description = "用户ID", required = true),
            @Parameter(name = "trainingId", description = "学修班ID", required = true)
    })
    @PreAuthorize("@ss.hasPermission('fabaosi:training-statistics:query')")
    public CommonResult<List<UserCourseCompletionRespVO>> getUserCourseCompletion(
            @RequestParam("userId") Long userId,
            @RequestParam("trainingId") Long trainingId) {
        return success(trainingStatisticsService.getUserCourseCompletion(userId, trainingId));
    }

}
