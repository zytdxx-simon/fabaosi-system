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

}
