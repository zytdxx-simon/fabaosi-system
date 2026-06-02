package com.qinlan.module.fabaosi.service.training;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.training.vo.TrainingPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.training.vo.TrainingSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.training.TrainingDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 培训课程 Service 接口
 *
 * @author fabaosi
 */
public interface TrainingService {

    /**
     * 创建培训课程
     */
    Long createTraining(@Valid TrainingSaveReqVO createReqVO);

    /**
     * 更新培训课程
     */
    void updateTraining(@Valid TrainingSaveReqVO updateReqVO);

    /**
     * 删除培训课程
     */
    void deleteTraining(Long id);

    /**
     * 获得培训课程
     */
    TrainingDO getTraining(Long id);

    /**
     * 获得培训课程分页
     */
    PageResult<TrainingDO> getTrainingPage(TrainingPageReqVO pageReqVO);

    /**
     * 更新培训课程状态（启用/停用）
     */
    void updateTrainingStatus(Long id, String status);

    /**
     * 获取公开培训列表（仅启用，按排序号排序）
     */
    List<TrainingDO> getPublicTrainingList();

}
