package com.qinlan.module.fabaosi.service.training;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.training.vo.TrainingStatisticsPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.training.vo.TrainingStatisticsRespVO;
import com.qinlan.module.fabaosi.controller.admin.training.vo.TrainingStatisticsSummaryRespVO;
import com.qinlan.module.fabaosi.controller.admin.training.vo.UserCourseCompletionRespVO;
import com.qinlan.module.fabaosi.controller.admin.training.vo.UserStudyNotesRespVO;

import java.util.List;

/**
 * 学修统计 Service 接口
 *
 * @author fabaosi
 */
public interface TrainingStatisticsService {

    /**
     * 获取学修统计分页
     */
    PageResult<TrainingStatisticsRespVO> getTrainingStatisticsPage(TrainingStatisticsPageReqVO pageReqVO);

    /**
     * 获取学修统计汇总
     */
    TrainingStatisticsSummaryRespVO getTrainingStatisticsSummary(Long trainingId);

    /**
     * 获取用户学习心得列表
     */
    List<UserStudyNotesRespVO> getUserStudyNotes(Long userId, Long trainingId);

    /**
     * 获取用户课程完成情况
     */
    List<UserCourseCompletionRespVO> getUserCourseCompletion(Long userId, Long trainingId);

}
