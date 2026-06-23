package com.qinlan.module.fabaosi.service.training;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qinlan.module.fabaosi.controller.admin.training.vo.TrainingPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.training.vo.TrainingSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.training.TrainingDO;
import com.qinlan.module.fabaosi.dal.mysql.training.TrainingMapper;
import com.qinlan.module.fabaosi.enums.RegistrationOpenEnum;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.*;

/**
 * 学修课程 Service 实现类
 *
 * @author fabaosi
 */
@Service
@Validated
public class TrainingServiceImpl implements TrainingService {

    @Resource
    private TrainingMapper trainingMapper;

    @Override
    public Long createTraining(TrainingSaveReqVO createReqVO) {
        TrainingDO training = new TrainingDO();
        training.setTitle(createReqVO.getTitle());
        training.setSubtitle(createReqVO.getSubtitle());
        training.setDescription(createReqVO.getDescription());
        training.setDuration(createReqVO.getDuration());
        training.setSchedule(createReqVO.getSchedule());
        training.setMaxParticipants(createReqVO.getMaxParticipants());
        training.setCurrentParticipants(0);
        training.setLevel(createReqVO.getLevel());
        training.setTheme(createReqVO.getTheme());
        training.setSort(createReqVO.getSort() != null ? createReqVO.getSort() : 0);
        training.setFormId(createReqVO.getFormId());
        training.setOpenRegistration(createReqVO.getOpenRegistration() != null ? createReqVO.getOpenRegistration() : RegistrationOpenEnum.OPEN);
        training.setStatus("ENABLE");

        trainingMapper.insert(training);
        return training.getId();
    }

    @Override
    public void updateTraining(TrainingSaveReqVO updateReqVO) {
        // 校验存在
        validateTrainingExists(updateReqVO.getId());

        // 更新
        TrainingDO updateObj = new TrainingDO();
        updateObj.setId(updateReqVO.getId());
        updateObj.setTitle(updateReqVO.getTitle());
        updateObj.setSubtitle(updateReqVO.getSubtitle());
        updateObj.setDescription(updateReqVO.getDescription());
        updateObj.setDuration(updateReqVO.getDuration());
        updateObj.setSchedule(updateReqVO.getSchedule());
        updateObj.setMaxParticipants(updateReqVO.getMaxParticipants());
        updateObj.setLevel(updateReqVO.getLevel());
        updateObj.setTheme(updateReqVO.getTheme());
        updateObj.setSort(updateReqVO.getSort());
        updateObj.setFormId(updateReqVO.getFormId());
        
        // openRegistration 必须有值，如果前端传了就更新，没传就查询原值
        String openRegistration = updateReqVO.getOpenRegistration();
        if (openRegistration != null) {
            updateObj.setOpenRegistration(openRegistration);
        } else {
            // 如果前端没传，查询数据库中的原值并保留
            TrainingDO existingDO = trainingMapper.selectById(updateReqVO.getId());
            if (existingDO != null && existingDO.getOpenRegistration() != null) {
                updateObj.setOpenRegistration(existingDO.getOpenRegistration());
            }
        }

        trainingMapper.updateById(updateObj);
    }

    @Override
    public void deleteTraining(Long id) {
        // 校验存在
        validateTrainingExists(id);
        // 删除
        trainingMapper.deleteById(id);
    }

    @Override
    public TrainingDO getTraining(Long id) {
        return trainingMapper.selectById(id);
    }

    @Override
    public PageResult<TrainingDO> getTrainingPage(TrainingPageReqVO pageReqVO) {
        return trainingMapper.selectPage(pageReqVO);
    }

    @Override
    public void updateTrainingStatus(Long id, String status) {
        // 校验存在
        validateTrainingExists(id);
        // 更新状态
        TrainingDO updateObj = new TrainingDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        trainingMapper.updateById(updateObj);
    }

    @Override
    public List<TrainingDO> getPublicTrainingList() {
        LambdaQueryWrapper<TrainingDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainingDO::getStatus, "ENABLE");
        wrapper.eq(TrainingDO::getOpenRegistration, RegistrationOpenEnum.OPEN);
        wrapper.orderByAsc(TrainingDO::getSort);
        wrapper.orderByDesc(TrainingDO::getId);
        return trainingMapper.selectList(wrapper);
    }

    private void validateTrainingExists(Long id) {
        if (trainingMapper.selectById(id) == null) {
            throw exception(TRAINING_NOT_EXISTS);
        }
    }

}
