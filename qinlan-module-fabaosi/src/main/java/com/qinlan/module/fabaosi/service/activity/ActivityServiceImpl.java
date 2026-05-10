package com.qinlan.module.fabaosi.service.activity;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.controller.admin.activity.vo.ActivityPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.activity.vo.ActivitySaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.activity.ActivityDO;
import com.qinlan.module.fabaosi.dal.mysql.activity.ActivityMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.ACTIVITY_NOT_EXISTS;

/**
 * Activity Service implementation.
 */
@Service
@Validated
public class ActivityServiceImpl implements ActivityService {

    @Resource
    private ActivityMapper activityMapper;

    @Override
    public Long createActivity(ActivitySaveReqVO createReqVO) {
        ActivityDO activity = BeanUtils.toBean(createReqVO, ActivityDO.class);
        activityMapper.insert(activity);
        return activity.getId();
    }

    @Override
    public void updateActivity(ActivitySaveReqVO updateReqVO) {
        validateActivityExists(updateReqVO.getId());
        ActivityDO updateObj = BeanUtils.toBean(updateReqVO, ActivityDO.class);
        activityMapper.updateById(updateObj);
    }

    @Override
    public void deleteActivity(Long id) {
        validateActivityExists(id);
        activityMapper.deleteById(id);
    }

    @Override
    public void deleteActivityList(List<Long> ids) {
        validateActivityExists(ids);
        activityMapper.deleteByIds(ids);
    }

    private void validateActivityExists(List<Long> ids) {
        List<ActivityDO> list = activityMapper.selectByIds(ids);
        if (CollUtil.isEmpty(list) || list.size() != ids.size()) {
            throw exception(ACTIVITY_NOT_EXISTS);
        }
    }

    private void validateActivityExists(Long id) {
        if (activityMapper.selectById(id) == null) {
            throw exception(ACTIVITY_NOT_EXISTS);
        }
    }

    @Override
    public ActivityDO getActivity(Long id) {
        return activityMapper.selectById(id);
    }

    @Override
    public PageResult<ActivityDO> getActivityPage(ActivityPageReqVO pageReqVO) {
        return activityMapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<ActivityDO> getPublicActivityPage(ActivityPageReqVO pageReqVO) {
        // 公开接口：只查询未删除的活动
        return activityMapper.selectPage(pageReqVO);
    }

    @Override
    public ActivityDO getPublicActivity(Long id) {
        // 公开接口：查询活动详情
        ActivityDO activity = activityMapper.selectById(id);
        if (activity == null) {
            throw exception(ACTIVITY_NOT_EXISTS);
        }
        return activity;
    }

    @Override
    public Long getRegisteredCount(Long activityId) {
        // 查询活动的已报名人数（通过FormSubmission表统计）
        // 需要注入FormSubmissionMapper
        return getRegisteredCountFromSubmission(activityId);
    }

    private Long getRegisteredCountFromSubmission(Long activityId) {
        // 这里需要查询FormSubmission表，统计bizType='activity'且bizId=activityId的记录数
        // 由于循环依赖问题，我们直接在Controller中查询
        return 0L;
    }

}
