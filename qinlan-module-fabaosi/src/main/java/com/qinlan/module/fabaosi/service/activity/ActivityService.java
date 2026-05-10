package com.qinlan.module.fabaosi.service.activity;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.activity.vo.ActivityPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.activity.vo.ActivitySaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.activity.ActivityDO;

import javax.validation.Valid;
import java.util.List;

/**
 * Activity Service.
 */
public interface ActivityService {

    Long createActivity(@Valid ActivitySaveReqVO createReqVO);

    void updateActivity(@Valid ActivitySaveReqVO updateReqVO);

    void deleteActivity(Long id);

    void deleteActivityList(List<Long> ids);

    ActivityDO getActivity(Long id);

    PageResult<ActivityDO> getActivityPage(ActivityPageReqVO pageReqVO);

    /**
     * 获取公开活动分页（无需登录，只返回未删除的活动）
     * 用于移动端访问
     */
    PageResult<ActivityDO> getPublicActivityPage(ActivityPageReqVO pageReqVO);

    /**
     * 获取公开活动详情（无需登录）
     * 用于移动端访问
     */
    ActivityDO getPublicActivity(Long id);

    /**
     * 获取活动已报名人数
     * @param activityId 活动ID
     * @return 已报名人数
     */
    Long getRegisteredCount(Long activityId);

}
