package com.qinlan.module.fabaosi.dal.mysql.activity;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.activity.vo.ActivityPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.activity.ActivityDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * Activity Mapper.
 */
@Mapper
public interface ActivityMapper extends BaseMapperX<ActivityDO> {

    default PageResult<ActivityDO> selectPage(ActivityPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ActivityDO>()
                .likeIfPresent(ActivityDO::getTitle, reqVO.getTitle())
                .eqIfPresent(ActivityDO::getNeedAccommodation, reqVO.getNeedAccommodation())
                .eqIfPresent(ActivityDO::getRegistrationFormId, reqVO.getRegistrationFormId())
                .betweenIfPresent(ActivityDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ActivityDO::getId));
    }

}
